package response;

public  class Response {
    public static  String createBullkStringResposne(String string){
        if(string == null){
            return "$-1\r\n";
        }
        return "$" + string.length() + CLRFEndString() + string + CLRFEndString();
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
    public static String createSimpleStringResponse(String str){
       
        return  "+"+str+CLRFEndString();
    }
    
}
