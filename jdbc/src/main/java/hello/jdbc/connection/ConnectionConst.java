package hello.jdbc.connection;

// 상수를 모아둔 것 뿐이므로 객체를 생성할 필요가없다.
// 그렇기 때문에 추상클래스로 만들어 생성을 막는다.
public abstract class ConnectionConst {
    public static final String URL = "jdbc:h2:tcp://localhost/~/test";
    public static final String USERNAME = "sa";
    public static final String PASSWORD = "";
}
