package cnu_game.controller;

import cnu_game.common.EndingType;
import cnu_game.common.GameConfig;
import cnu_game.common.ItemType;
import cnu_game.common.Screen;
import cnu_game.model.GameState;
import cnu_game.model.ItemEffectManager;
import cnu_game.model.boss.BattleOutcome;
import cnu_game.model.boss.BattlePhase;
import cnu_game.model.boss.BossBalance;
import cnu_game.model.boss.BossBattleModel;
import cnu_game.model.boss.BossSkill;
import cnu_game.view.boss.BossAttackPanel;
import cnu_game.view.boss.BossDodgePanel;
import cnu_game.view.boss.FadeOverlay;

import javax.swing.JOptionPane;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;
import java.util.Random;

/**
 * UC6 학년 진급 보스전을 진행하는 컨트롤러.
 * A의 '학년 진급' 버튼이 ctx.showScreen(Screen.BOSS_ATTACK)을 호출하면
 * 화면이 서서히 밝아지며 전투가 시작된다. 화면 전환은 모두 페이드로 이어진다.
 */
public class BossBattleController {

    /** 공유 객체 보관함. */
    private final GameContext ctx;
    /** 난수 생성기. */
    private final Random rnd = new Random();
    /** 사용할 전투 기술 목록. */
    private final List<BossSkill> skills = BossSkill.createDefaultSkills();
    /** 화면 전환용 검은 막. */
    private final FadeOverlay fade = new FadeOverlay();
    /** 공격 단계 화면. */
    private final BossAttackPanel attackPanel;
    /** 탄막 회피 단계 화면. */
    private final BossDodgePanel dodgePanel;
    /** 진행 중인 전투 모델. */
    private BossBattleModel model;
    /** 전투 진행 중 여부. */
    private boolean inBattle;

    /**
     * 컨트롤러를 만든다. 창의 글래스 패널을 페이드용 막으로 바꾼다.
     *
     * @param ctx 공유 객체 보관함
     */
    public BossBattleController(GameContext ctx) {
        this.ctx = ctx;
        ctx.getFrame().setGlassPane(fade);
        this.attackPanel = new BossAttackPanel(skills, this::onSkillSelected, this::onItemClicked);
        this.dodgePanel = new BossDodgePanel();
        attackPanel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                if (!inBattle) {
                    startBattle();
                }
            }
        });
    }

    /**
     * 공격 단계 화면을 반환한다.
     *
     * @return 공격 단계 패널
     */
    public BossAttackPanel getAttackPanel() {
        return attackPanel;
    }

    /**
     * 탄막 회피 화면을 반환한다.
     *
     * @return 회피 단계 패널
     */
    public BossDodgePanel getDodgePanel() {
        return dodgePanel;
    }

    /** 보스전을 시작한다. 보스 버프를 소모하고 AI 안경 발동을 판정한다. */
    private void startBattle() {
        GameState state = ctx.getState();
        ItemEffectManager effects = ctx.getEffects();
        int grade = state.getGrade();
        int level = state.getPlayer().getIntelLevel();

        boolean energy = effects.consumeBossBuff(ItemType.ENERGY_DRINK);
        boolean senior = effects.consumeBossBuff(ItemType.SENIOR_ADVICE);
        boolean glasses = effects.consumeBossBuff(ItemType.AI_GLASSES);
        boolean glassesWorks = false;
        if (glasses) {
            glassesWorks = rnd.nextDouble() < GameConfig.AI_GLASSES_SUCCESS_RATE;
            if (!glassesWorks) {
                ctx.getEndingController().start(EndingType.EXPELLED);
                return;
            }
        }

        model = new BossBattleModel(grade, level, energy, senior, glassesWorks);
        inBattle = true;
        attackPanel.refresh(model, "기술을 선택하세요!");
        fade.fadeIn(BossBalance.ENTER_FADE_MS);
    }

    /** 아이템 버튼을 눌렀을 때 이번 전투에 적용된 아이템을 보여 준다. */
    private void onItemClicked() {
        if (model == null) {
            return;
        }
        JOptionPane.showMessageDialog(ctx.getFrame(), model.getBuffSummary(),
                "적용된 아이템", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * 기술이 선택됐을 때 처리한다.
     *
     * @param skill 선택된 기술
     */
    private void onSkillSelected(BossSkill skill) {
        if (model == null || model.getPhase() != BattlePhase.PLAYER_ATTACK) {
            return;
        }
        int oldHp = model.getBossHp();
        int dmg = model.playerAttack(skill);
        boolean hit = dmg > 0;
        String message = hit
                ? skill.getName() + "! 보스에게 " + Math.min(dmg, oldHp) + " 피해!"
                : skill.getName() + "... 빗나갔다!";
        attackPanel.playAttack(skill, hit, oldHp, message, this::afterAttack);
    }

    /** 공격 연출이 끝난 뒤 처리한다. 보스가 쓰러졌으면 정산, 아니면 페이드로 회피 화면에 들어간다. */
    private void afterAttack() {
        if (model.getPhase() == BattlePhase.END) {
            finishBattle();
            return;
        }
        fade.transition(BossBalance.FADE_MS,
                () -> {
                    ctx.showScreen(Screen.BOSS_DODGE);
                    dodgePanel.prepare(model);
                },
                () -> dodgePanel.start(model, this::onDodgeFinished));
    }

    /** 회피 단계가 끝났을 때 처리한다. */
    private void onDodgeFinished() {
        if (model.getPhase() == BattlePhase.END) {
            finishBattle();
            return;
        }
        fade.transition(BossBalance.FADE_MS,
                () -> {
                    attackPanel.refresh(model, "공격을 버텨 냈다! 다음 기술을 선택하세요.");
                    ctx.showScreen(Screen.BOSS_ATTACK);
                },
                null);
    }

    /** 전투를 마무리한다. 학점 기록, 진급, 엔딩 진입을 처리한다. */
    private void finishBattle() {
        inBattle = false;
        BattleOutcome outcome = model.getOutcome();
        int grade = model.getGrade();

        String summary = String.format("%s%n보스 남은 체력 %.0f%%  →  등급 %s (학점 %.1f)%n%s",
                outcome.isDefeated() ? "보스를 격파했다!" : "쓰러졌다...",
                outcome.getRemainPercent(), outcome.getLetterText(), outcome.getGpa(),
                outcome.isPromoted() ? "진급!" : "F 학점으로 진급할 수 없다. 다시 도전하자.");
        JOptionPane.showMessageDialog(ctx.getFrame(), summary,
                BossBalance.BOSS_NAMES[grade - 1], JOptionPane.INFORMATION_MESSAGE);

        if (outcome.isPromoted()) {
            ctx.getState().setGpa(grade, outcome.getGpa());
            if (grade >= GameConfig.MAX_GRADE) {
                fade.transition(BossBalance.FADE_MS, () -> ctx.getEndingController().startClear(), null);
                return;
            }
            ctx.getState().promote();
        }
        fade.transition(BossBalance.FADE_MS, () -> ctx.showScreen(Screen.CLICKER), null);
    }
}
