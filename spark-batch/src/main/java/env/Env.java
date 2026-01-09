package env;

public  class Env {

    public static String getByKey(String k, String defaultValue) {
        String v = System.getenv(k);
        return (v != null && !v.isBlank()) ? v : defaultValue;
    }
}
