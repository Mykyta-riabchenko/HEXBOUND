package com.dev.hexbound;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import com.dev.hexbound.ai.GreyboxAi;
import com.dev.hexbound.core.AbilityDef;
import com.dev.hexbound.core.ActionPreview;
import com.dev.hexbound.core.BattleCommand;
import com.dev.hexbound.core.BattleEvent;
import com.dev.hexbound.core.BattleSimulation;
import com.dev.hexbound.core.BattleState;
import com.dev.hexbound.core.CommandResult;
import com.dev.hexbound.core.ContentLoader;
import com.dev.hexbound.core.GameContent;
import com.dev.hexbound.core.HexCoord;
import com.dev.hexbound.core.HexGrid;
import com.dev.hexbound.core.RitualDef;
import com.dev.hexbound.core.UnitState;
import com.dev.hexbound.save.CampaignProgress;
import com.dev.hexbound.save.LocalCampaignStore;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Landscape entry point for the playable greybox battle. */
public final class BattleActivity extends Activity {
    private static final String SCENARIO_ID = "ashen_marches_greybox";

    private GameContent content;
    private Bitmap homeArtwork;
    private LocalCampaignStore campaignStore;
    private CampaignProgress campaignProgress = CampaignProgress.empty();
    private boolean resultRecordedForBattle;
    private String activeScenarioId = SCENARIO_ID;
    private BattleSimulation simulation;
    private BattleState battle;
    private GameView gameView;
    private Screen screen = Screen.HOME;

    private enum Screen { HOME, BATTLE, RESULTS }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setStatusBarColor(Color.rgb(13, 19, 34));
        getWindow().setNavigationBarColor(Color.rgb(13, 19, 34));
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        getWindow().getDecorView().setSystemUiVisibility(
                android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
                        | android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        try {
            content = ContentLoader.load(readAsset("data/game_content.json"));
            campaignStore = new LocalCampaignStore(this);
            try {
                campaignProgress = campaignStore.read();
            } catch (RuntimeException saveError) {
                Toast.makeText(this, "Saved progress could not be read; this match can still be played.",
                        Toast.LENGTH_LONG).show();
            }
            // Generated locally in ComfyUI with Animagine XL 4.0 (seed 761204122).
            try (InputStream artwork = getAssets().open("images/ashen_marches_key_art.png")) {
                homeArtwork = BitmapFactory.decodeStream(artwork);
            }
            simulation = new BattleSimulation(content);
            showScreen();
        } catch (Exception e) {
            Toast.makeText(this, "Could not load battle content: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private String readAsset(String name) throws IOException {
        try (InputStream input = getAssets().open(name);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            return new String(output.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private void startBattle() {
        startBattle(SCENARIO_ID);
    }

    private void startBattle(String scenarioId) {
        activeScenarioId = scenarioId;
        battle = simulation.createBattle(activeScenarioId);
        resultRecordedForBattle = false;
        CommandResult start = simulation.startBattle(battle);
        if (!start.accepted) {
            Toast.makeText(this, start.message, Toast.LENGTH_LONG).show();
            return;
        }
        screen = Screen.BATTLE;
        showScreen();
        runEnemyTurns();
    }

    private void showScreen() {
        gameView = new GameView(this);
        setContentView(gameView);
    }

    private void submit(BattleCommand command) {
        if (battle == null || command == null || battle.isTerminal()) return;
        CommandResult result = simulation.execute(battle, command);
        if (!result.accepted) {
            Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show();
            return;
        }
        if (battle.isTerminal()) {
            recordBattleResult();
            screen = Screen.RESULTS;
            showScreen();
            return;
        }
        runEnemyTurns();
        if (battle.isTerminal()) {
            screen = Screen.RESULTS;
            showScreen();
        } else if (gameView != null) {
            gameView.clearSelection();
            gameView.invalidate();
        }
    }

    private void runEnemyTurns() {
        int commandLimit = 30;
        while (battle != null && !battle.isTerminal() && battle.activeSide() == HexGrid.Side.B
                && commandLimit-- > 0) {
            BattleCommand command = GreyboxAi.chooseCommand(simulation, battle);
            if (command == null) break;
            CommandResult result = simulation.execute(battle, command);
            if (!result.accepted) {
                // The AI uses the same validator as players; a rejected intent is
                // treated as a bug and the unit safely guards to keep the battle moving.
                UnitState active = battle.activeUnit();
                if (active == null || active.side() != HexGrid.Side.B) break;
                result = simulation.execute(battle, BattleCommand.guard(active.id()));
                if (!result.accepted) break;
            }
        }
        if (battle != null && battle.isTerminal()) {
            recordBattleResult();
            screen = Screen.RESULTS;
            showScreen();
        }
        if (gameView != null) gameView.invalidate();
    }

    private void restartToHome() {
        battle = null;
        screen = Screen.HOME;
        showScreen();
    }

    private void recordBattleResult() {
        if (resultRecordedForBattle || battle == null || !battle.isTerminal()) return;
        try {
            campaignProgress = campaignStore.recordResult(battle.scenarioId(), battle.outcome().name());
            resultRecordedForBattle = true;
        } catch (RuntimeException saveError) {
            Toast.makeText(this, "Battle ended, but its result could not be saved.", Toast.LENGTH_LONG).show();
        }
    }

    private final class GameView extends android.view.View {
        private final BattleCanvas canvas;

        GameView(Activity context) {
            super(context);
            canvas = new BattleCanvas(getResources().getDisplayMetrics().density);
            setFocusable(true);
        }

        void clearSelection() { canvas.clearSelection(); }

        @Override
        protected void onDraw(android.graphics.Canvas target) {
            super.onDraw(target);
            canvas.draw(target, getWidth(), getHeight(), screen, battle, content);
        }

        @Override
        public boolean onTouchEvent(android.view.MotionEvent event) {
            if (event.getAction() != android.view.MotionEvent.ACTION_UP) return true;
            if (screen == Screen.HOME) {
                if (canvas.startButton.contains(event.getX(), event.getY())) startBattle();
                else if (canvas.ritualPracticeButton.contains(event.getX(), event.getY())) {
                    startBattle("ember_arc_practice");
                }
            } else if (screen == Screen.RESULTS) {
                if (canvas.rematchButton.contains(event.getX(), event.getY())) startBattle(activeScenarioId);
                else if (canvas.homeButton.contains(event.getX(), event.getY())) restartToHome();
            } else if (screen == Screen.BATTLE) {
                canvas.handleBattleTap(event.getX(), event.getY(), battle, content, simulation);
            }
            invalidate();
            return true;
        }
    }

    private final class BattleCanvas {
        private final int BG = Color.rgb(13, 19, 34);
        private final int PANEL = Color.rgb(22, 31, 51);
        private final int TILE = Color.rgb(32, 48, 69);
        private final int TILE_ALT = Color.rgb(37, 56, 76);
        private final int TEXT = Color.rgb(239, 242, 248);
        private final int MUTED = Color.rgb(164, 178, 198);
        private final int BLUE = Color.rgb(69, 161, 232);
        private final int RED = Color.rgb(240, 104, 97);
        private final int GOLD = Color.rgb(244, 194, 98);
        private final android.graphics.Paint paint = new android.graphics.Paint(3);
        private final float density;
        private final Rect startButton = new Rect();
        private final Rect ritualPracticeButton = new Rect();
        private final Rect rematchButton = new Rect();
        private final Rect homeButton = new Rect();
        private final Rect[] actionButtons = new Rect[6];

        private float width;
        private float height;
        private float unit;
        private float boardRight;
        private float boardTop;
        private float boardBottom;
        private float hexSize;
        private float boardLeft;
        private String selectedAbilityId;
        private boolean moveMode;
        private boolean ritualMode;
        private boolean ritualSelectingTargets;
        private String selectedRitualId;
        private boolean ritualButtonDisabled;
        private HexCoord pendingCell;
        private List<String> pendingTargets = new ArrayList<>();
        private List<String> ritualParticipants = new ArrayList<>();
        private List<String> ritualTargets = new ArrayList<>();
        private ActionPreview preview;
        private String notice = "Select a command, then a target";
        private int selectedAction = -1;

        BattleCanvas(float density) { this.density = density; }

        void draw(android.graphics.Canvas c, int pxWidth, int pxHeight, Screen screen,
                  BattleState state, GameContent content) {
            width = pxWidth;
            height = pxHeight;
            unit = density;
            c.drawColor(BG);
            if (screen == Screen.HOME) drawHome(c);
            else if (screen == Screen.RESULTS) drawResults(c, state);
            else if (state != null) drawBattle(c, state, content);
        }

        private void drawHome(android.graphics.Canvas c) {
            if (homeArtwork != null) {
                float scale = Math.max(width / homeArtwork.getWidth(), height / homeArtwork.getHeight());
                float drawWidth = homeArtwork.getWidth() * scale;
                float drawHeight = homeArtwork.getHeight() * scale;
                android.graphics.RectF destination = new android.graphics.RectF(
                        (width - drawWidth) / 2, (height - drawHeight) / 2,
                        (width + drawWidth) / 2, (height + drawHeight) / 2);
                paint.setColor(Color.WHITE);
                c.drawBitmap(homeArtwork, null, destination, paint);
                paint.setColor(Color.argb(128, 9, 15, 28));
                c.drawRect(0, 0, width, height, paint);
                paint.setShader(new android.graphics.LinearGradient(0, 0, width * .74f, 0,
                        Color.argb(190, 9, 15, 28), Color.argb(15, 9, 15, 28),
                        android.graphics.Shader.TileMode.CLAMP));
                c.drawRect(0, 0, width, height, paint);
                paint.setShader(null);
            } else {
                c.drawColor(BG);
            }
            paint.setStyle(android.graphics.Paint.Style.FILL);
            text(c, "HEXBOUND", width * .5f, height * .31f, 42 * unit, TEXT, true, true);
            text(c, "TACTICAL RPG  •  ASHEN MARCHES", width * .5f, height * .43f,
                    14 * unit, MUTED, false, true);
            text(c, "3 heroes. One battlefield. Every move matters.", width * .5f, height * .51f,
                    16 * unit, TEXT, false, true);
            float bw = Math.min(250 * unit, width * .36f);
            float bh = 54 * unit;
            float gap = 12 * unit;
            float buttonTop = height * .60f;
            startButton.set(width * .5f - gap / 2 - bw, buttonTop,
                    width * .5f - gap / 2, buttonTop + bh);
            ritualPracticeButton.set(width * .5f + gap / 2, buttonTop,
                    width * .5f + gap / 2 + bw, buttonTop + bh);
            button(c, startButton, "START SPARRING", BLUE, TEXT, true);
            button(c, ritualPracticeButton, "RITUAL PRACTICE", PANEL, TEXT, false);
            text(c, "Offline • 3 vs 3 • turn-based", width * .5f, buttonTop + bh + 29 * unit,
                    12 * unit, MUTED, false, true);
            if (campaignProgress.lastOutcome != null) {
                String outcome = "SIDE_A_VICTORY".equals(campaignProgress.lastOutcome) ? "Victory"
                        : "SIDE_B_VICTORY".equals(campaignProgress.lastOutcome) ? "Defeat" : "Draw";
                text(c, "Last sparring: " + outcome + "   •   Cleared: "
                                + campaignProgress.clearedScenarioIds.size(),
                        width * .5f, buttonTop + bh + 51 * unit, 11 * unit, MUTED, false, true);
            }
        }

        private void drawResults(android.graphics.Canvas c, BattleState state) {
            drawBattle(c, state, content);
            paint.setColor(Color.argb(210, 8, 13, 24));
            c.drawRect(0, 0, width, height, paint);
            String result = state.outcome() == BattleState.Outcome.SIDE_A_VICTORY
                    ? "VICTORY" : state.outcome() == BattleState.Outcome.DRAW ? "DRAW" : "DEFEAT";
            int tint = state.outcome() == BattleState.Outcome.SIDE_A_VICTORY ? GOLD : TEXT;
            text(c, result, width * .5f, height * .35f, 38 * unit, tint, true, true);
            text(c, state.outcomeReason(), width * .5f, height * .45f, 15 * unit, TEXT, false, true);
            float bw = Math.min(220 * unit, width * .32f);
            float bh = 54 * unit;
            rematchButton.set(width * .5f - bw - 8 * unit, height * .58f,
                    width * .5f - 8 * unit, height * .58f + bh);
            homeButton.set(width * .5f + 8 * unit, height * .58f,
                    width * .5f + bw + 8 * unit, height * .58f + bh);
            button(c, rematchButton, "REMATCH", BLUE, TEXT, true);
            button(c, homeButton, "MAIN MENU", PANEL, TEXT, false);
        }

        private void drawBattle(android.graphics.Canvas c, BattleState state, GameContent content) {
            float header = 42 * unit;
            float footer = 76 * unit;
            boardRight = width * .69f;
            boardTop = header + 6 * unit;
            boardBottom = height - footer - 6 * unit;
            boardLeft = 8 * unit;
            float maxHexWidth = (boardRight - boardLeft - 20 * unit) / 20.8f;
            float maxHexHeight = (boardBottom - boardTop - 12 * unit) / 8.0f;
            hexSize = Math.max(12 * unit, Math.min(maxHexWidth, maxHexHeight));

            paint.setColor(PANEL);
            c.drawRect(0, 0, width, header, paint);
            text(c, "HEXBOUND", 14 * unit, 27 * unit, 16 * unit, GOLD, true, false);
            String turn = "ROUND " + state.round() + "   •   "
                    + (state.activeUnit() == null ? "BATTLE ENDED" : state.activeUnit().name() + " ACTS");
            text(c, turn, width * .42f, 27 * unit, 13 * unit, TEXT, true, true);

            drawBoard(c, state, content);
            drawInfoPanel(c, state, content, header, footer);
            drawActions(c, state, content, footer);
        }

        private void drawBoard(android.graphics.Canvas c, BattleState state, GameContent content) {
            paint.setStyle(android.graphics.Paint.Style.FILL);
            HexGrid.Reachable reachable = null;
            UnitState active = state.activeUnit();
            if (moveMode && active != null && active.side() == HexGrid.Side.A) {
                reachable = simulation.reachableCells(state, active);
            }
            List<HexCoord> affected = preview == null ? Collections.<HexCoord>emptyList() : preview.affectedCells;
            for (HexCoord cell : HexGrid.allCells()) {
                float[] center = center(cell);
                int color = ((cell.q + cell.r) & 1) == 0 ? TILE : TILE_ALT;
                if (reachable != null && reachable.canReach(cell)) color = Color.rgb(53, 87, 105);
                if (affected.contains(cell) || (pendingCell != null && pendingCell.equals(cell))) {
                    color = Color.rgb(119, 90, 50);
                }
                if (selectedCell(state, cell)) color = Color.rgb(81, 102, 139);
                drawHex(c, center[0], center[1], hexSize * .94f, color,
                        Color.rgb(64, 82, 105), 1.0f * unit);
                text(c, cell.q + "," + cell.r, center[0], center[1] + 3 * unit,
                        7.5f * unit, Color.rgb(119, 137, 159), false, true);

                UnitState occupant = state.unitAt(cell);
                if (occupant != null) drawUnit(c, occupant, center[0], center[1], hexSize, content,
                        active != null && occupant.id().equals(active.id()));
            }
        }

        private boolean selectedCell(BattleState state, HexCoord cell) {
            return state.activeUnit() != null && state.activeUnit().position().equals(cell);
        }

        private void drawUnit(android.graphics.Canvas c, UnitState unitState, float x, float y,
                              float size, GameContent content, boolean active) {
            float radius = size * .48f;
            paint.setColor(unitState.side() == HexGrid.Side.A ? BLUE : RED);
            c.drawCircle(x, y - size * .04f, radius, paint);
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeWidth((active ? 3.2f : 1.6f) * unit);
            paint.setColor(active ? GOLD : Color.rgb(238, 241, 247));
            c.drawCircle(x, y - size * .04f, radius, paint);
            paint.setStyle(android.graphics.Paint.Style.FILL);
            ClassDefInfo classInfo = classInfo(content, unitState.classId());
            text(c, classInfo.symbol, x, y + size * .11f, size * .55f, TEXT, true, true);
            float barWidth = size * .9f;
            float barY = y + size * .48f;
            paint.setColor(Color.rgb(50, 55, 66));
            c.drawRoundRect(x - barWidth / 2, barY, x + barWidth / 2, barY + 4 * unit, 2 * unit, 2 * unit, paint);
            paint.setColor(unitState.side() == HexGrid.Side.A ? Color.rgb(90, 213, 176) : Color.rgb(249, 128, 113));
            float hpRatio = Math.max(0, unitState.hp()) / (float) unitState.maxHp();
            c.drawRoundRect(x - barWidth / 2, barY, x - barWidth / 2 + barWidth * hpRatio,
                    barY + 4 * unit, 2 * unit, 2 * unit, paint);
        }

        private void drawInfoPanel(android.graphics.Canvas c, BattleState state, GameContent content,
                                   float header, float footer) {
            float left = boardRight + 5 * unit;
            float right = width - 8 * unit;
            paint.setColor(PANEL);
            c.drawRoundRect(left, header + 5 * unit, right, height - footer - 5 * unit,
                    12 * unit, 12 * unit, paint);
            UnitState active = state.activeUnit();
            float x = left + 12 * unit;
            float y = header + 28 * unit;
            float line = 19 * unit;
            text(c, active == null ? "Battle" : active.name(), x, y, 15 * unit, GOLD, true, false);
            y += line;
            if (active != null) {
                text(c, content.classDef(active.classId()).name + "  •  Side " + active.side(),
                        x, y, 10.5f * unit, MUTED, false, false);
                y += line;
                text(c, "HP  " + active.hp() + " / " + active.maxHp()
                                + (active.totalShield() > 0 ? "   +" + active.totalShield() + " shield" : ""),
                        x, y, 11 * unit, TEXT, true, false);
                y += line;
                text(c, active.resourceId() + "  " + active.resource() + "/" + active.resourceCap()
                                + "     Charge  " + active.charge() + "/" + active.chargeMax(),
                        x, y, 9.5f * unit, MUTED, false, false);
                y += line;
                String statuses = "Status: ";
                if (active.statuses().isEmpty()) statuses += "none";
                else {
                    for (int i = 0; i < active.statuses().size(); i++) {
                        if (i > 0) statuses += ", ";
                        statuses += active.statuses().get(i).statusId;
                    }
                }
                text(c, statuses, x, y, 9.5f * unit, MUTED, false, false);
            }
            float logY = Math.max(y + 22 * unit, height * .61f);
            text(c, "BATTLE LOG", x, logY, 9 * unit, GOLD, true, false);
            logY += 15 * unit;
            List<BattleEvent> events = state.eventLog();
            int start = Math.max(0, events.size() - 3);
            for (int i = start; i < events.size(); i++) {
                BattleEvent event = events.get(i);
                String message = event.message;
                if (message.length() > 36) message = message.substring(0, 34) + "…";
                text(c, message, x, logY, 8.5f * unit, MUTED, false, false);
                logY += 13 * unit;
            }
            if (!notice.isEmpty()) {
                text(c, fitText(c, notice, right - x - 10 * unit, 8.5f * unit),
                        x, height - footer - 16 * unit, 8.5f * unit, TEXT, false, false);
            }
            if (preview != null && preview.legal) {
                int detailIndex = ritualMode && preview.lines.size() > 1 ? 1 : 0;
                String detail = preview.lines.isEmpty() ? preview.message : preview.lines.get(detailIndex);
                text(c, fitText(c, detail, right - x - 10 * unit, 8 * unit), x,
                        height - footer - 3 * unit, 8 * unit, GOLD, false, false);
            }
            drawInitiative(c, state, x, right, header);
        }

        private void drawInitiative(android.graphics.Canvas c, BattleState state, float x, float right, float header) {
            String a = queueLine(state, HexGrid.Side.A);
            String b = queueLine(state, HexGrid.Side.B);
            text(c, fitText(c, "A  " + a, (width - x - 14 * unit), 8 * unit),
                    x, header + 145 * unit, 8 * unit, BLUE, false, false);
            text(c, fitText(c, "B  " + b, (width - x - 14 * unit), 8 * unit),
                    x, header + 158 * unit, 8 * unit, RED, false, false);
        }

        private String queueLine(BattleState state, HexGrid.Side side) {
            List<String> ids = new ArrayList<>();
            UnitState active = state.activeUnit();
            if (active != null && active.side() == side) ids.add(active.name());
            for (String id : state.remainingQueue(side)) {
                UnitState unitState = state.unit(id);
                if (unitState != null && unitState.isAlive()) ids.add(unitState.name());
            }
            String line = "";
            for (String name : ids) line += (line.isEmpty() ? "" : "  ›  ") + name;
            return line.isEmpty() ? "—" : line;
        }

        private void drawActions(android.graphics.Canvas c, BattleState state, GameContent content, float footer) {
            float top = height - footer + 4 * unit;
            float margin = 8 * unit;
            float gap = 5 * unit;
            float buttonWidth = (width - 2 * margin - 5 * gap) / 6;
            String[] labels = new String[6];
            UnitState active = state.activeUnit();
            if (active != null && active.side() == HexGrid.Side.A) {
                List<String> abilityIds = content.classDef(active.classId()).abilities;
                for (int i = 0; i < 3; i++) {
                    AbilityDef ability = content.ability(abilityIds.get(i));
                    String label = ability.name;
                    if (ability.chargeCost > 0) label += "  " + active.charge() + "%";
                    if (ability.resourceCost > 0) label += "  " + active.resource() + "/" + ability.resourceCost;
                    labels[i] = label;
                }
                String ritualId = availableRitualId(active, content);
                ritualButtonDisabled = ritualId == null;
                labels[3] = ritualMode && preview != null && preview.legal ? "CONFIRM RITUAL"
                        : ritualId == null ? "RITUAL" : content.ritual(ritualId).name;
                labels[4] = moveMode ? (pendingCell == null ? "TAP DESTINATION" : "CONFIRM MOVE") : "MOVE";
                labels[5] = (selectedAction >= 0 || moveMode || ritualMode) ? "CANCEL" : "GUARD";
            } else {
                ritualButtonDisabled = true;
                labels = new String[] {"ATTACK", "DEFENSE", "ULTIMATE", "RITUAL", "MOVE", "GUARD"};
            }
            for (int i = 0; i < 5; i++) {
                drawActionButton(c, i, margin + i * (buttonWidth + gap), top, buttonWidth, labels[i]);
            }
            drawActionButton(c, 5, margin + 5 * (buttonWidth + gap), top, buttonWidth, labels[5]);
        }

        private void drawActionButton(android.graphics.Canvas c, int index, float left, float top,
                                      float buttonWidth, String label) {
            actionButtons[index] = new Rect(left, top, left + buttonWidth, height - 7 * unit);
            if (index == 3 && ritualButtonDisabled && !ritualMode) {
                button(c, actionButtons[index], label, PANEL, MUTED, false);
                return;
            }
            if (index == selectedAction && index < 3 && preview != null && preview.legal && hasPendingTarget()) {
                label = "CONFIRM";
            }
            boolean chosen = index == selectedAction || (index == 3 && ritualMode) || (index == 4 && moveMode);
            button(c, actionButtons[index], label, chosen ? GOLD : PANEL,
                    chosen ? BG : TEXT, chosen);
        }

        private void handleBattleTap(float x, float y, BattleState state, GameContent content,
                                     BattleSimulation simulation) {
            if (state == null || state.isTerminal() || state.activeUnit() == null
                    || state.activeSide() != HexGrid.Side.A) return;
            for (int i = 0; i < actionButtons.length; i++) {
                if (actionButtons[i] != null && actionButtons[i].contains(x, y)) {
                    onActionTap(i, state, content, simulation);
                    return;
                }
            }
            HexCoord cell = hitCell(x, y);
            if (cell == null) return;
            if (ritualMode) {
                selectRitualUnit(cell, state, simulation);
            } else if (moveMode) {
                if (pendingCell != null && pendingCell.equals(cell)) {
                    submit(BattleCommand.move(state.activeUnitId(), pendingCell));
                    return;
                }
                HexGrid.Reachable reachable = simulation.reachableCells(state, state.activeUnit());
                if (reachable.canReach(cell)) {
                    pendingCell = cell;
                    preview = null;
                    notice = "Move to (" + cell.q + "," + cell.r + ")? Tap MOVE to confirm";
                } else notice = "That cell is not reachable";
                return;
            }
            if (selectedAbilityId != null) {
                selectAbilityTarget(cell, state, content, simulation);
            } else {
                UnitState unitState = state.unitAt(cell);
                if (unitState != null) notice = unitState.name() + "  •  " + unitState.hp() + "/" + unitState.maxHp() + " HP";
            }
        }

        private void onActionTap(int index, BattleState state, GameContent content, BattleSimulation simulation) {
            UnitState actor = state.activeUnit();
            if (actor == null || actor.side() != HexGrid.Side.A) return;
            if (index == 5) {
                if (selectedAction >= 0 || moveMode || ritualMode) {
                    clearSelection();
                    return;
                }
                clearSelection();
                submit(BattleCommand.guard(actor.id()));
                return;
            }
            if (index == 4) {
                if (moveMode && pendingCell != null) {
                    HexCoord destination = pendingCell;
                    clearSelection();
                    submit(BattleCommand.move(actor.id(), destination));
                } else {
                    clearSelection();
                    moveMode = true;
                    selectedAction = 3;
                    notice = "Choose a highlighted reachable cell";
                }
                return;
            }
            if (index == 3) {
                if (ritualMode) {
                    if (preview != null && preview.legal) commitRitual(actor);
                    else notice = preview == null ? "Complete the participant and target selection" : preview.message;
                } else {
                    String ritualId = availableRitualId(actor, content);
                    if (ritualId == null) {
                        notice = actor.name() + " has no quick ritual in this greybox kit";
                        return;
                    }
                    clearSelection();
                    ritualMode = true;
                    selectedRitualId = ritualId;
                    ritualParticipants.add(actor.id());
                    selectedAction = 3;
                    RitualDef ritual = content.ritual(ritualId);
                    notice = ritual.name + " • choose " + (ritual.participantCount - 1)
                            + " available ally participant" + (ritual.participantCount == 2 ? "" : "s");
                }
                return;
            }

            List<String> abilityIds = content.classDef(actor.classId()).abilities;
            String abilityId = abilityIds.get(index);
            if (abilityId.equals(selectedAbilityId) && hasPendingTarget()) {
                commitAbility(actor, abilityId);
                return;
            }
            clearSelection();
            selectedAbilityId = abilityId;
            selectedAction = index;
            AbilityDef ability = content.ability(abilityId);
            if ("SELF".equals(ability.targetType)) {
                preview = simulation.previewAbility(state, abilityId, null, Collections.<String>emptyList());
                notice = preview.legal ? "Use " + ability.name + "? Tap again to confirm" : preview.message;
            } else if ("ENEMY_UNITS".equals(ability.targetType)) {
                notice = "Select " + ability.targetUnitMin + "-" + ability.targetUnitMax + " marked targets, then confirm";
            } else {
                notice = "Choose a legal target on the board";
            }
        }

        private boolean hasPendingTarget() {
            return pendingCell != null || !pendingTargets.isEmpty()
                    || (preview != null && preview.legal && selectedAbilityId != null
                    && "SELF".equals(content.ability(selectedAbilityId).targetType));
        }

        private void selectAbilityTarget(HexCoord cell, BattleState state, GameContent content,
                                         BattleSimulation simulation) {
            AbilityDef ability = content.ability(selectedAbilityId);
            UnitState occupant = state.unitAt(cell);
            if ("CELL".equals(ability.targetType)) {
                ActionPreview candidate = simulation.previewAbility(state, ability.id, cell,
                        Collections.<String>emptyList());
                if (candidate.legal) {
                    pendingCell = cell;
                    preview = candidate;
                    notice = ability.name + " preview • tap " + ability.name + " again to confirm";
                } else notice = candidate.message;
            } else if ("ENEMY_UNIT".equals(ability.targetType) || "ALLY_UNIT".equals(ability.targetType)) {
                if (occupant == null) { notice = "Choose an occupied unit cell"; return; }
                List<String> ids = Collections.singletonList(occupant.id());
                ActionPreview candidate = simulation.previewAbility(state, ability.id, null, ids);
                if (candidate.legal) {
                    pendingTargets = new ArrayList<>(ids);
                    preview = candidate;
                    notice = ability.name + " preview • tap ability again to confirm";
                } else notice = candidate.message;
            } else if ("ENEMY_UNITS".equals(ability.targetType)) {
                if (occupant == null || occupant.side() != state.activeSide().other()
                        || (ability.requiresStatus != null && !occupant.hasStatus(ability.requiresStatus))) {
                    notice = "Choose an eligible enemy";
                    return;
                }
                if (pendingTargets.contains(occupant.id())) pendingTargets.remove(occupant.id());
                else if (pendingTargets.size() < ability.targetUnitMax) pendingTargets.add(occupant.id());
                preview = simulation.previewAbility(state, ability.id, null, pendingTargets);
                notice = pendingTargets.size() < ability.targetUnitMin
                        ? "Select at least " + ability.targetUnitMin + " eligible enemies"
                        : (preview.legal ? "Targets selected • tap ability to confirm" : preview.message);
            }
        }

        private void commitAbility(UnitState actor, String abilityId) {
            AbilityDef ability = content.ability(abilityId);
            BattleCommand command;
            if ("CELL".equals(ability.targetType)) {
                command = BattleCommand.useAbilityOnCell(actor.id(), abilityId, pendingCell);
            } else {
                command = BattleCommand.useAbility(actor.id(), abilityId, null, pendingTargets);
            }
            clearSelection();
            submit(command);
        }

        private void selectRitualUnit(HexCoord cell, BattleState state, BattleSimulation simulation) {
            RitualDef ritual = content.ritual(selectedRitualId);
            UnitState tapped = state.unitAt(cell);
            if (tapped == null || !tapped.isAlive()) {
                notice = "Choose a living ritual target";
                return;
            }
            if (!ritualSelectingTargets) {
                if (tapped.side() != HexGrid.Side.A) return;
                if (tapped.id().equals(state.activeUnitId())) return;
                if (tapped.exhausted() || tapped.committed() || simulation.hasStatusFlag(tapped, "preventsMainAction")
                        || simulation.hasStatusFlag(tapped, "skipsMainAction")) {
                    notice = tapped.name() + " has already acted or cannot commit";
                    return;
                }
                if (ritualParticipants.contains(tapped.id())) ritualParticipants.remove(tapped.id());
                else if (ritualParticipants.size() < 3) ritualParticipants.add(tapped.id());
                if (ritualParticipants.size() == ritual.participantCount) {
                    ritualSelectingTargets = true;
                    ritualTargets.clear();
                    if (RitualDef.EFFECT_TRIANGLE_SHIELD.equals(ritual.effectType)) {
                        ritualTargets.addAll(ritualParticipants);
                        notice = "Triangle selected • choose allies to shield, then confirm";
                    } else {
                        notice = "Participants ready • choose an enemy target";
                    }
                } else {
                    notice = "Participants " + ritualParticipants.size() + "/" + ritual.participantCount
                            + " • choose adjacent allies";
                    return;
                }
            } else {
                boolean shield = RitualDef.EFFECT_TRIANGLE_SHIELD.equals(ritual.effectType);
                if (shield && tapped.side() != HexGrid.Side.A) return;
                if (!shield && tapped.side() == HexGrid.Side.A) return;
                if (ritualTargets.contains(tapped.id())) ritualTargets.remove(tapped.id());
                else if (shield && ritualTargets.size() < ritual.maxShieldTargets) ritualTargets.add(tapped.id());
                else if (!shield) {
                    ritualTargets.clear();
                    ritualTargets.add(tapped.id());
                }
            }
            preview = simulation.previewRitual(state, selectedRitualId, ritualParticipants,
                    null, ritualTargets);
            notice = preview.legal ? ritual.name + " ready • tap CONFIRM RITUAL" : preview.message;
        }

        private void commitRitual(UnitState actor) {
            BattleCommand command = BattleCommand.ritual(actor.id(), selectedRitualId,
                    ritualParticipants, null, ritualTargets);
            clearSelection();
            submit(command);
        }

        private String availableRitualId(UnitState actor, GameContent content) {
            if (actor == null) return null;
            List<RitualDef> rituals = content.allRituals();
            for (RitualDef ritual : rituals) {
                if (!"QUICK".equals(ritual.kind) || ritual.participantTags.isEmpty()) continue;
                String requiredTag = ritual.participantTags.get(0);
                if (requiredTag == null || "any".equals(requiredTag)
                        || content.classDef(actor.classId()).hasTag(requiredTag)) return ritual.id;
            }
            return null;
        }

        private void clearSelection() {
            selectedAbilityId = null;
            moveMode = false;
            ritualMode = false;
            ritualSelectingTargets = false;
            selectedRitualId = null;
            pendingCell = null;
            pendingTargets.clear();
            ritualParticipants.clear();
            ritualTargets.clear();
            preview = null;
            selectedAction = -1;
            notice = "Select a command, then a target";
        }

        private HexCoord hitCell(float x, float y) {
            HexCoord closest = null;
            float best = hexSize * 1.05f;
            for (HexCoord cell : HexGrid.allCells()) {
                float[] center = center(cell);
                float dx = center[0] - x;
                float dy = center[1] - y;
                float distance = (float) Math.sqrt(dx * dx + dy * dy);
                if (distance < best) { best = distance; closest = cell; }
            }
            return closest;
        }

        private float[] center(HexCoord cell) {
            float x = boardLeft + hexSize + (float) Math.sqrt(3) * hexSize * (cell.q + cell.r / 2f);
            float y = boardTop + hexSize + hexSize * 1.5f * cell.r;
            return new float[] {x, y};
        }

        private void drawHex(android.graphics.Canvas c, float cx, float cy, float radius,
                             int fill, int stroke, float strokeWidth) {
            android.graphics.Path path = new android.graphics.Path();
            for (int i = 0; i < 6; i++) {
                double angle = Math.toRadians(30 + i * 60);
                float x = cx + (float) Math.cos(angle) * radius;
                float y = cy + (float) Math.sin(angle) * radius;
                if (i == 0) path.moveTo(x, y); else path.lineTo(x, y);
            }
            path.close();
            paint.setStyle(android.graphics.Paint.Style.FILL);
            paint.setColor(fill);
            c.drawPath(path, paint);
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeWidth(strokeWidth);
            paint.setColor(stroke);
            c.drawPath(path, paint);
            paint.setStyle(android.graphics.Paint.Style.FILL);
        }

        private void button(android.graphics.Canvas c, Rect r, String label, int fill,
                            int textColor, boolean strong) {
            paint.setStyle(android.graphics.Paint.Style.FILL);
            paint.setColor(fill);
            c.drawRoundRect(r.left, r.top, r.right, r.bottom, 9 * unit, 9 * unit, paint);
            if (!strong) {
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                paint.setStrokeWidth(1 * unit);
                paint.setColor(Color.rgb(68, 87, 111));
                c.drawRoundRect(r.left, r.top, r.right, r.bottom, 9 * unit, 9 * unit, paint);
                paint.setStyle(android.graphics.Paint.Style.FILL);
            }
            text(c, label, (r.left + r.right) / 2, (r.top + r.bottom) / 2 + 4 * unit,
                    Math.min(11 * unit, (r.right - r.left) / Math.max(7, label.length() * .58f)),
                    textColor, true, true);
        }

        private void text(android.graphics.Canvas c, String text, float x, float baseline,
                          float size, int color, boolean bold, boolean centered) {
            paint.setStyle(android.graphics.Paint.Style.FILL);
            paint.setColor(color);
            paint.setTextSize(size);
            paint.setTypeface(bold ? android.graphics.Typeface.create("sans-serif", 700)
                    : android.graphics.Typeface.create("sans-serif", 400));
            paint.setTextAlign(centered ? android.graphics.Paint.Align.CENTER : android.graphics.Paint.Align.LEFT);
            c.drawText(text, x, baseline, paint);
        }

        private String fitText(android.graphics.Canvas c, String value, float maxWidth, float size) {
            paint.setTextSize(size);
            String result = value;
            while (result.length() > 5 && paint.measureText(result) > maxWidth) {
                result = result.substring(0, result.length() - 2) + "…";
            }
            return result;
        }

        private ClassDefInfo classInfo(GameContent content, String classId) {
            if ("knight".equals(classId)) return new ClassDefInfo("K");
            if ("pyromancer".equals(classId)) return new ClassDefInfo("P");
            if ("hunter".equals(classId)) return new ClassDefInfo("H");
            return new ClassDefInfo("?");
        }
    }

    private static final class ClassDefInfo {
        final String symbol;
        ClassDefInfo(String symbol) { this.symbol = symbol; }
    }

    private static final class Rect {
        float left, top, right, bottom;
        Rect() { }
        Rect(float left, float top, float right, float bottom) { set(left, top, right, bottom); }
        void set(float left, float top, float right, float bottom) {
            this.left = left; this.top = top; this.right = right; this.bottom = bottom;
        }
        boolean contains(float x, float y) { return x >= left && x <= right && y >= top && y <= bottom; }
    }
}
