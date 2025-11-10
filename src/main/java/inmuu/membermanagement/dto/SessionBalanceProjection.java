package inmuu.membermanagement.dto;

public interface SessionBalanceProjection {
    Long    getClassId();
    Integer getBalance();
    Integer getTotalClassCount();
    String  getLatestRound();
}
