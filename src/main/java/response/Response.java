package response;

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

    public static String createArrayResponse(String[] arr) {
        StringBuilder sb = new StringBuilder();
        sb.append('*');
        sb.append(arr.length);
        sb.append(CRLEndString());
        for (var data : arr) {
            sb.append(data);
        }
        sb.append(CRLEndString());
        return sb.toString();
    }

    public static String createSimpleStringResponse(String str) {

        return "+" + str + CRLEndString();
    }

    public static String createIntegerResponse(int n) {
        return ":" + n + "\r\n";
    }

}
