#requires -Version 5.1
<#
.SYNOPSIS
Verifies the local HEXBOUND multi-agent Git branch/worktree topology.

.DESCRIPTION
Checks the shared repository config, required branches, expected linked worktree
paths, checked-out branch per worktree, clean working trees, the origin URL,
coordination files and per-role message directories. Exits 0 when every check
passes and 1 otherwise.

.PARAMETER RepoRoot
Path to the repository checkout to inspect. Defaults to the parent of this script.

.PARAMETER WorktreeBase
Directory containing the linked role worktrees. Defaults to C:/Users/mykyt/.codex/worktrees.

.PARAMETER ExpectedOrigin
Expected origin URL. Defaults to the HEXBOUND GitHub repository.
#>
[CmdletBinding()]
param(
    [string]$RepoRoot,
    [string]$WorktreeBase = 'C:/Users/mykyt/.codex/worktrees',
    [string]$ExpectedOrigin = 'https://github.com/Mykyta-riabchenko/HEXBOUND.git'
)

$ErrorActionPreference = 'Stop'

if (-not $RepoRoot) {
    $RepoRoot = Split-Path -Parent $PSScriptRoot
}
if (-not (Test-Path -LiteralPath $RepoRoot -PathType Container)) {
    Write-Host "FAIL: repository root not found: $RepoRoot"
    exit 1
}
$RepoRoot = (Resolve-Path -LiteralPath $RepoRoot).Path
$WorktreeBase = $WorktreeBase.TrimEnd('/')

$script:failures = New-Object System.Collections.Generic.List[string]
$script:rows = New-Object System.Collections.Generic.List[object]

function Add-Failure {
    param([string]$Message)
    $script:failures.Add($Message) | Out-Null
    Write-Host "FAIL: $Message"
}

function Invoke-GitAt {
    param(
        [string]$Path,
        [Parameter(ValueFromRemainingArguments = $true)][string[]]$GitArgs
    )
    $output = & git -C $Path @GitArgs 2>&1
    return [pscustomobject]@{
        ExitCode = $LASTEXITCODE
        Output   = @($output | ForEach-Object { "$_" })
    }
}

# 1. Repository sanity
$inside = Invoke-GitAt $RepoRoot 'rev-parse' '--is-inside-work-tree'
if ($inside.ExitCode -ne 0 -or ($inside.Output -join '') -ne 'true') {
    Add-Failure "Not a Git work tree: $RepoRoot"
} else {
    Write-Host "PASS: repository work tree: $RepoRoot"
}

# 2. Expected branches and worktree paths
$agentRoles = @('gpt-design', 'deepseek-engine', 'art', 'ui-ux', 'ai', 'multiplayer', 'progression', 'qa')
$expected = New-Object System.Collections.Generic.List[object]
$expected.Add([pscustomobject]@{ Branch = 'main';    Path = $RepoRoot.Replace('\', '/') })
$expected.Add([pscustomobject]@{ Branch = 'develop'; Path = "$WorktreeBase/integration/HEXBOUND" })
foreach ($role in $agentRoles) {
    $expected.Add([pscustomobject]@{ Branch = "agent/$role"; Path = "$WorktreeBase/$role/HEXBOUND" })
}

function Get-NormalizedPath {
    param([string]$Path)
    return $Path.Replace('\', '/').TrimEnd('/')
}

# 3. Parse worktree list
$wtResult = Invoke-GitAt $RepoRoot 'worktree' 'list' '--porcelain'
$worktrees = @()
if ($wtResult.ExitCode -ne 0) {
    Add-Failure "git worktree list failed: $($wtResult.Output -join ' ')"
} else {
    $current = $null
    foreach ($line in $wtResult.Output) {
        if ($line -match '^worktree\s+(.+)$') {
            if ($current) { $worktrees += $current }
            $current = [pscustomobject]@{ Path = (Get-NormalizedPath $Matches[1]); Branch = $null; Head = $null; Detached = $false; Bare = $false }
        } elseif ($line -match '^HEAD\s+([0-9a-f]+)$') {
            if ($current) { $current.Head = $Matches[1] }
        } elseif ($line -match '^branch\s+refs/heads/(.+)$') {
            if ($current) { $current.Branch = $Matches[1] }
        } elseif ($line -eq 'detached') {
            if ($current) { $current.Detached = $true }
        } elseif ($line -eq 'bare') {
            if ($current) { $current.Bare = $true }
        }
    }
    if ($current) { $worktrees += $current }
}

# 4. Required local branches and one worktree per branch
foreach ($item in $expected) {
    $ref = Invoke-GitAt $RepoRoot 'show-ref' '--verify' '--quiet' "refs/heads/$($item.Branch)"
    if ($ref.ExitCode -ne 0) {
        Add-Failure "Missing local branch: $($item.Branch)"
    }
    $matchesForBranch = @($worktrees | Where-Object { $_.Branch -eq $item.Branch })
    if ($matchesForBranch.Count -ne 1) {
        Add-Failure "Branch $($item.Branch) is checked out in $($matchesForBranch.Count) worktrees (expected 1)"
    }
}

# 5. Per-worktree checks
foreach ($item in $expected) {
    $wt = $worktrees | Where-Object { $_.Branch -eq $item.Branch } | Select-Object -First 1
    if (-not $wt) { continue }

    if ((Get-NormalizedPath $wt.Path) -ne (Get-NormalizedPath $item.Path)) {
        Add-Failure "Branch $($item.Branch) is in '$($wt.Path)' but expected '$($item.Path)'"
    }

    if (-not (Test-Path -LiteralPath $wt.Path -PathType Container)) {
        Add-Failure "Worktree directory missing for $($item.Branch): $($wt.Path)"
        continue
    }

    $headRef = Invoke-GitAt $wt.Path 'symbolic-ref' '--quiet' '--short' 'HEAD'
    $actualBranch = ($headRef.Output -join '').Trim()
    if ($headRef.ExitCode -ne 0 -or $actualBranch -ne $item.Branch) {
        Add-Failure "Worktree '$($wt.Path)' has HEAD '$actualBranch' (expected '$($item.Branch)')"
    }

    $status = Invoke-GitAt $wt.Path 'status' '--porcelain=v1'
    $dirty = @($status.Output | Where-Object { $_ -ne '' })
    if ($dirty.Count -gt 0) {
        Add-Failure "Worktree '$($wt.Path)' has uncommitted changes: $($dirty -join '; ')"
    }

    $short = ''
    if ($wt.Head) { $short = $wt.Head.Substring(0, [Math]::Min(7, $wt.Head.Length)) }

    $script:rows.Add([pscustomobject]@{
        Branch   = $item.Branch
        Head     = $short
        Clean    = ($dirty.Count -eq 0)
        Worktree = $wt.Path
    })
}

# 6. Unexpected extra worktrees / duplicate branch checkouts
$knownBranches = @($expected | ForEach-Object { $_.Branch })
foreach ($wt in $worktrees) {
    if ($wt.Detached) {
        Add-Failure "Detached HEAD worktree found: $($wt.Path)"
    } elseif ($wt.Branch -and ($knownBranches -notcontains $wt.Branch)) {
        Write-Host "NOTE: additional worktree on branch '$($wt.Branch)': $($wt.Path)"
    }
}

# 7. Remote URL
$remote = Invoke-GitAt $RepoRoot 'remote' 'get-url' 'origin'
if ($remote.ExitCode -ne 0) {
    Add-Failure "Remote 'origin' is not configured"
} else {
    $url = ($remote.Output -join '').Trim()
    if ($url -ne $ExpectedOrigin) {
        Add-Failure "origin URL is '$url' (expected '$ExpectedOrigin')"
    } else {
        Write-Host "PASS: origin -> $url"
    }
}

# 8. Coordination files and message directories
$coordFiles = @(
    'AGENTS.md',
    'coordination/README.md',
    'coordination/BOARD.md',
    'coordination/MESSAGE_BOARD.md',
    'coordination/AGENT_REGISTRY.md',
    'coordination/DECISIONS.md',
    'coordination/INTERFACES.md',
    'coordination/INTEGRATION_LOG.md',
    'coordination/GITHUB_SETUP.md',
    'coordination/messages/MESSAGE_FORMAT.md'
)
foreach ($relative in $coordFiles) {
    if (-not (Test-Path -LiteralPath (Join-Path $RepoRoot $relative) -PathType Leaf)) {
        Add-Failure "Missing coordination file: $relative"
    }
}
$roles = @('integration') + $agentRoles
foreach ($role in $roles) {
    foreach ($box in @('inbox', 'outbox')) {
        $dir = Join-Path $RepoRoot "coordination/messages/$role/$box"
        if (-not (Test-Path -LiteralPath $dir -PathType Container)) {
            Add-Failure "Missing message directory: coordination/messages/$role/$box"
        }
    }
}

# 9. Report
Write-Host ''
Write-Host 'Workspace summary:'
$script:rows | Format-Table -AutoSize | Out-String -Width 240 | Write-Host

if ($script:failures.Count -eq 0) {
    Write-Host 'RESULT: PASS - all workspace checks passed.'
    exit 0
} else {
    Write-Host "RESULT: FAIL - $($script:failures.Count) check(s) failed."
    exit 1
}
