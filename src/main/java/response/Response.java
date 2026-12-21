package response;

import java.nio.charset.StandardCharsets;
public class Response {

    public static String createBulkStringResponse(String string) {
        if (string == null) {
            return "$-1\r\n";
        }
        return "$" + string.length() + CRLEndString() + string + CRLEndString();
    }

    private static String CRLEndString() {
        return "\r\n";
    }

    public static String createArrayOfBulkStringsResponse(String[] arr) {
        StringBuilder sb = new StringBuilder();
        sb.append('*').append(arr.length).append("\r\n");
        for (String s : arr) {
            byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
            sb.append('$').append(bytes.length).append("\r\n");
            sb.append(s).append("\r\n");
        }
        return sb.toString();
    }

    public static String createSimpleStringResponse(String str) {

        return "+" + str + CRLEndString();
    }

    public static String createIntegerResponse(int n) {
        return ":" + n + "\r\n";
    }

}
