#requires -Version 5.1
<#
.SYNOPSIS
Verifies the local HEXBOUND multi-agent Git branch/worktree topology.

.DESCRIPTION
Checks the shared repository config, required branches, expected linked worktree
paths, checked-out branch per worktree, the origin URL, coordination files and
per-role message directories. Uncommitted changes in a worktree are reported as
WIP, not as a failure, because agents work in progress inside their own worktrees.
Exits 0 when every structural check passes and 1 otherwise.

.PARAMETER RepoRoot
Any checkout of the repository to inspect through. Defaults to the parent of this
script. The script resolves all linked worktrees from the shared Git directory, so
it can be run from the root checkout or from a linked worktree.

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

function Get-NormalizedPath {
    param([string]$Path)
    return $Path.Replace('\', '/').TrimEnd('/')
}

# 1. Repository sanity
$inside = Invoke-GitAt $RepoRoot 'rev-parse' '--is-inside-work-tree'
if ($inside.ExitCode -ne 0 -or ($inside.Output -join '') -ne 'true') {
    Add-Failure "Not a Git work tree: $RepoRoot"
    exit 1
}
Write-Host "PASS: repository work tree: $RepoRoot"

# 2. Expected topology
$agentRoles = @('gpt-design', 'deepseek-engine', 'art', 'ui-ux', 'ai', 'multiplayer', 'progression', 'qa')

# 3. Parse worktree list
$wtResult = Invoke-GitAt $RepoRoot 'worktree' 'list' '--porcelain'
$worktrees = @()
if ($wtResult.ExitCode -ne 0) {
    Add-Failure "git worktree list failed: $($wtResult.Output -join ' ')"
    exit 1
}
$current = $null
foreach ($line in $wtResult.Output) {
    if ($line -match '^worktree\s+(.+)$') {
        if ($current) { $worktrees += $current }
        $current = [pscustomobject]@{ Path = (Get-NormalizedPath $Matches[1]); Branch = $null; Head = $null; Detached = $false; Bare = $false; Dirty = @() }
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

# 4. Every required branch exists locally
$requiredBranches = @('main', 'develop')
foreach ($role in $agentRoles) { $requiredBranches += "agent/$role" }
foreach ($branch in $requiredBranches) {
    $ref = Invoke-GitAt $RepoRoot 'show-ref' '--verify' '--quiet' "refs/heads/$branch"
    if ($ref.ExitCode -ne 0) {
        Add-Failure "Missing local branch: $branch"
    }
}

# 5. No branch checked out in more than one worktree
$duplicates = @($worktrees | Where-Object { $_.Branch } | Group-Object Branch | Where-Object { $_.Count -gt 1 })
foreach ($dup in $duplicates) {
    Add-Failure "Branch '$($dup.Name)' is checked out in $($dup.Count) worktrees (expected at most 1)"
}

function Add-Row {
    param([string]$Branch, [object]$Worktree)
    $short = ''
    if ($Worktree.Head) { $short = $Worktree.Head.Substring(0, [Math]::Min(7, $Worktree.Head.Length)) }
    $state = 'Clean'
    if ($Worktree.Dirty.Count -gt 0) { $state = "WIP ($($Worktree.Dirty.Count))" }
    $script:rows.Add([pscustomobject]@{
        Branch   = $Branch
        Head     = $short
        State    = $state
        Worktree = $Worktree.Path
    })
}

function Test-Worktree {
    param([object]$Worktree, [string]$Label)
    if ($Worktree.Detached) {
        Add-Failure "Detached HEAD in worktree for $Label : $($Worktree.Path)"
    }
    if (-not (Test-Path -LiteralPath $Worktree.Path -PathType Container)) {
        Add-Failure "Worktree directory missing for $Label : $($Worktree.Path)"
        return $false
    }
    $status = Invoke-GitAt $Worktree.Path 'status' '--porcelain=v1'
    $dirty = @($status.Output | Where-Object { $_ -ne '' })
    $Worktree.Dirty = $dirty
    if ($dirty.Count -gt 0) {
        Write-Host "NOTE: WIP in $($Worktree.Path) : $($dirty -join '; ')"
    }
    return $true
}

# 6. main checkout at the repository root (git lists the main worktree first)
if ($worktrees.Count -eq 0) {
    Add-Failure 'git worktree list returned no worktrees'
    exit 1
}
$mainExpected = $worktrees[0].Path
$mainWt = $worktrees[0]
if ($mainWt.Branch -ne 'main') {
    Add-Failure "Root checkout ($mainExpected) is on '$($mainWt.Branch)' (expected 'main')"
}
if (Test-Worktree $mainWt 'main') { Add-Row $mainWt.Branch $mainWt }

# 7. integration worktree on develop or a task branch based on develop
$integrationExpected = Get-NormalizedPath "$WorktreeBase/integration/HEXBOUND"
$integrationWt = $worktrees | Where-Object { $_.Path -eq $integrationExpected } | Select-Object -First 1
if (-not $integrationWt) {
    Add-Failure "Missing integration worktree at $integrationExpected (branch develop)"
} else {
    $onDevelop = ($integrationWt.Branch -eq 'develop')
    $onTaskBranch = ($integrationWt.Branch -like 'task/*')
    if (-not $onDevelop -and -not $onTaskBranch) {
        Add-Failure "Integration worktree is on '$($integrationWt.Branch)' (expected 'develop' or a 'task/*' branch)"
    }
    if ($onTaskBranch) {
        $ancestor = Invoke-GitAt $integrationWt.Path 'merge-base' '--is-ancestor' 'develop' 'HEAD'
        if ($ancestor.ExitCode -ne 0) {
            Add-Failure "Task branch '$($integrationWt.Branch)' in '$integrationExpected' is not based on 'develop'"
        }
    }
    if (Test-Worktree $integrationWt 'develop') { Add-Row $integrationWt.Branch $integrationWt }
}

# 8. One worktree per agent role at the expected path, on the role branch or a task branch
foreach ($role in $agentRoles) {
    $roleBranch = "agent/$role"
    $expectedPath = Get-NormalizedPath "$WorktreeBase/$role/HEXBOUND"
    $wt = $worktrees | Where-Object { $_.Path -eq $expectedPath } | Select-Object -First 1
    if (-not $wt) {
        Add-Failure "Missing worktree for $role at $expectedPath"
        continue
    }
    $onRoleBranch = ($wt.Branch -eq $roleBranch)
    $onTaskBranch = ($wt.Branch -like 'task/*')
    if (-not $onRoleBranch -and -not $onTaskBranch) {
        Add-Failure "Worktree '$expectedPath' is on '$($wt.Branch)' (expected '$roleBranch' or a 'task/*' branch)"
    }
    if ($onTaskBranch) {
        $ancestor = Invoke-GitAt $wt.Path 'merge-base' '--is-ancestor' $roleBranch 'HEAD'
        if ($ancestor.ExitCode -ne 0) {
            Add-Failure "Task branch '$($wt.Branch)' in '$expectedPath' is not based on '$roleBranch'"
        }
    }
    if (Test-Worktree $wt $role) { Add-Row $wt.Branch $wt }
}

# 9. Informational notes for any extra worktrees
$knownPaths = @($mainExpected, $integrationExpected) + @($agentRoles | ForEach-Object { Get-NormalizedPath "$WorktreeBase/$_/HEXBOUND" })
foreach ($wt in $worktrees) {
    if ($knownPaths -notcontains $wt.Path) {
        Write-Host "NOTE: additional worktree on branch '$($wt.Branch)': $($wt.Path)"
    }
}

# 10. Remote URL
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

# 11. Coordination files and message directories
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

# 12. Report
Write-Host ''
Write-Host 'Workspace summary:'
$script:rows | Format-Table -AutoSize | Out-String -Width 240 | Write-Host

if ($script:failures.Count -eq 0) {
    Write-Host 'RESULT: PASS - all workspace structural checks passed.'
    exit 0
} else {
    Write-Host "RESULT: FAIL - $($script:failures.Count) check(s) failed."
    exit 1
}
