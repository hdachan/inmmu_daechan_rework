package inmuu.membermanagement.config;

import lombok.Getter;
import org.hibernate.resource.jdbc.spi.StatementInspector;
import org.springframework.stereotype.Component;

@Component
public class QueryCountInspector implements StatementInspector {

    private final ThreadLocal<Counter> queryCount = new ThreadLocal<>();

    //요청이 시작될 때 실행하며, 쿼리 개수를 0으로 초기화하고 시작 시간을 기록
    public void startCounter() {
        queryCount.set(new Counter(0L, System.currentTimeMillis()));
    }

    //현재 요청의 쿼리 개수와 실행 시간을 가져옴
    public Counter getQueryCount() {
        return queryCount.get();
    }

    //요청이 종료되면 데이터 삭제
    public void clearCounter() {
        queryCount.remove();
    }

    //hibernate가 실행하는 모든 SQL을 가로채어 쿼리 개수(count)를 증가
    @Override
    public String inspect(String sql) {
        Counter counter = queryCount.get();
        if (counter != null) {
            counter.increaseCount();
        }
        return sql; // SQL을 변경하지 않고 그대로 반환
    }

    @Getter
    static class Counter {
        private Long count;
        private Long time;

        public Counter(Long count, Long time) {
            this.count = count;
            this.time = time;
        }

        public void increaseCount() {
            count++;
        }
    }
}
