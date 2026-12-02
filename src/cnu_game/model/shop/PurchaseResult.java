// ===== cnu_game/model/shop/PurchaseResult.java =====
package cnu_game.model.shop;

/**
 * 상점 구매 시도의 결과. (Use Case 4)
 */
public enum PurchaseResult {

    /** 구매 성공. 용돈이 차감되고 아이템 효과가 발동됨. */
    SUCCESS,

    /** 용돈 부족으로 실패. 용돈은 차감되지 않음. */
    NOT_ENOUGH_MONEY,

    /** 이미 보유 중인 영구/보스 버프 아이템이라 구매할 수 없음. */
    ALREADY_OWNED
}