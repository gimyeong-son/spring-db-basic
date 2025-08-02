## 커넥션 풀
### 데이터베이스 커넥션을 획득 과정
  - [1] 애플리케이션 로직은 DB 드라이버를 통해 커넥션을 조회한다.
  - [2] DB 드라이버는 DB와 TCP/IP 커넥션을 연결한다.
    - 이 과정에서 3 way handshake와 같은 TCP/IP 연결을 위한 네트워크 동작이 발생한다.
  - [3] DB 드라이버는 TCP/IP 커넥션이 연결되면 ID, PW와 기타 부가정보를 DB에 전달한다.
  - [4] DB는 ID, PW를 통해 내부 인증을 완료하고, 내부에 DB 세션을 생성한다.
  - [5] DB는 커넥션 생성이 완료되었다는 응답을 보낸다.
  - [6] DB 드라이버는 커넥션 객체를 생성해서 클라이언트에 반환한다.

### 커넥션 풀을 사용하는 이유
- 위와 같이 커넥션을 새로 만드는 것은 과정도 복잡하고 시간도 많이 소모되는 일이다.
- SQL 실행시간 뿐만 아니라 커넥션을 새로 만드는 시간이 추가되어 응답 속도에 영향을 준다.
- 이런 문제를 해결하는 아이디어가 바로 커넥션을 미리 생성해두고 사용하는 커넥션 풀이라는 방법이다.
- 이미 연결된 커넥션을 기본값 10개(변경가능)를 미리 DB와 연결해두고 요청이 오면 사용하고 사용이 끝나면 다시 커넥션을 반환한다.
- 스프링은 기본적으로 커넥션 풀을 위해서 hikariCP 라이브러리를 사용하며 권장한다.

### DataSource 이해
- 커넥션을 생성하는 방법
  - [1] JDBC DriverManager를 직접 사용해서 사용, 계속해서 신규 커넥션 생성
  - [2] DBCP2 커넥션 풀을 사용해서 풀에서 조회
  - [3] HikariCP 커넥션 풀을 사용해서 풀에서 조회
- 위와 같은 방법들이 존재하는데 문제가 있다.
  - 커넥션의 획득방법을 변경하면 애플리케이션 코드를 함께 변경해야한다.
  - 자바에서는 이런 문제를 해결하기 위해 javax.sql.DataSource라는 인터페이스를 제공한다.
  - DataSource는 커넥션을 획득하는 방법을 추상화하는 인터페이스이다.
  - 이 인터페이스의 핵심 기능은 커넥션 조회 하나이다.
- 설정과 사용의 분리
``` java
// DataSource를 사용하면 설정과 사용을 분리해 유연하게 처리가 가능하다.
@Test
void dataSourceDriverManager() throws SQLException {
    // DriverManagerDataSource - 항상 새로운 커넥션을 획득
    DriverManagerDataSource dataSource = new DriverManagerDataSource(URL, USERNAME, PASSWORD);
    useDataSource(dataSource);
}

// 커넥션 풀
@Test
void dataSourceConnectionPool() throws SQLException, InterruptedException {
    // 커넥션 풀링
    HikariDataSource dataSource = new HikariDataSource();
    dataSource.setJdbcUrl(URL);
    dataSource.setUsername(USERNAME);
    dataSource.setPassword(PASSWORD);
    dataSource.setMaximumPoolSize(10);
    dataSource.setPoolName("MyPool");
    useDataSource(dataSource);
    Thread.sleep(1000);
}

private void useDataSource(DataSource dataSource) throws SQLException {
    Connection con1 = dataSource.getConnection();
    Connection con2 = dataSource.getConnection();
    log.info("connection={}, class={}", con1, con1.getClass());
    log.info("connection={}, class={}", con2, con2.getClass());
}
```