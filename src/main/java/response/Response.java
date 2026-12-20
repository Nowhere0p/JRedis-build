package response;

public  class Response {
    public static  String createBullkStringResposne(String string){
        if(string == null){
            return "$-1\r\n";
        }
        String[] strings=  string.split(" ");
        StringBuilder sb =new StringBuilder();
        for(var str :strings){
            int length = str.length();
            sb.append('$'); sb.append(length);
            sb.append(CLRFEndString());
            sb.append(str);
            sb.append(CLRFEndString());
        }
    return sb.toString();
    }
    private static String CLRFEndString(){
        return "\r\n";
    }

    public static String createArrayResponse(String[] arr){
        StringBuilder sb =new StringBuilder();
        sb.append('*');
        sb.append(arr.length);
        sb.append(CLRFEndString());
        for(var data:arr){
            sb.append(data);
        }
        sb.append(CLRFEndString());
        return  sb.toString();
    }
}
