package inmuu.membermanagement.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SessionBalanceTotalClassDTO {

    private Long classId;
    private int balance;
    private int totalClassCount;
    private String latestRound;


    public SessionBalanceTotalClassDTO(int balance, int totalClassCount){
        this.balance = balance;
        this.totalClassCount = totalClassCount;
    }
}
