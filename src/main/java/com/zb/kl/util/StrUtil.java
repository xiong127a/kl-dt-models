package com.zb.kl.util;

import cn.hutool.core.text.CharSequenceUtil;

import java.io.ByteArrayInputStream;
import java.sql.Blob;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 字符串工具类
 */
public class StrUtil {

    public static final int INDEX_NOT_FOUND = -1;
    public static final String EMPTY = "";

    /**
     * 字符串是否为空，空的定义如下:<br>
     * 1、为null <br>
     * 2、为""<br>
     *
     * @param str 被检测的字符串
     * @return 是否为空
     */
    public static boolean isEmpty(CharSequence str) {
        return str == null || str.length() == 0;
    }

    public static boolean isNotEmpty(CharSequence str) {
        return !isEmpty(str);
    }

    //截取正数第二个"_"后面的内容
    public static String substringTest03() {
        String str = "0123456_89_sdfdsdsf_23423_auauauau";
        //获得第一个点的位置
        int index = str.indexOf("_");
        System.out.println("获得第一个点的位置:" + index);
        //根据第一个点的位置 获得第二个点的位置
        index = str.indexOf("_", index + 1);
        System.out.println("根据第一个点的位置 获得第二个点的位置:" + index);
        //根据第二个点的位置，截取 字符串。得到结果 result
        String result = str.substring(index + 1);
        //输出结果
        System.out.println("输出结果:" + result);


        return str;
    }

    /**
     * 截取分隔字符串之前的字符<br>
     *
     * <pre>
     * StrUtil.subFrontChar("abcba", "b") = "a"
     * StrUtil.subFrontChar("abc", "a")   = ""
     * </pre>
     *
     * @param string 被查找的字符串
     * @param separator 查找的字符串
     * @return 切割后的字符串
     */
    public static String subFrontChar(CharSequence string, CharSequence separator) {
        if (isEmpty(string)) {
            return null == string ? null : string.toString();
        }
        if (separator == null) {
            return EMPTY;
        }
        final String str = string.toString().replace(" ","");
        final String sep = separator.toString();
        final int pos = str.indexOf(sep);
        if (INDEX_NOT_FOUND == pos || (string.length() - 1) == pos) {
            return EMPTY;
        }
        //如果是第一个字符,则返回空
        if (0 == pos){
            return "";
        }else if (0 == pos-1){
            //如果是第2个字符,则返回第一个字符
            return str.substring(0, 1);
        }else{
            return str.substring(pos-1, pos);
        }
    }

    /**
     * 截取分隔字符串之后的字符<br>
     *
     * <pre>
     * StrUtil.subNextChar("abcba", "b") = "a"
     * StrUtil.subNextChar("abc", "c")   = ""
     * </pre>
     *
     * @param expression 被查找的字符串
     * @param separator 分隔字符串（不包括）
     * @return 切割后的字符串
     */
    public static String subNextChar(CharSequence expression, CharSequence separator) {
        if (isEmpty(expression)) {
            return null == expression ? null : expression.toString();
        }
        if (separator == null) {
            return EMPTY;
        }
        final String str = expression.toString().replace(" ","");
        final String sep = separator.toString();
        final int pos = str.indexOf(sep);
        if (INDEX_NOT_FOUND == pos || (expression.length() - 1) == pos) {
            return EMPTY;
        }
        //如果separator在最后位置，则返回空
        if (str.length() < pos + separator.length()+1){
            return "";
        }else{
            return str.substring(pos + separator.length(), pos + separator.length()+1);
        }
    }

    /**
     * 获取当前对象的下一个操作符:+、-、*、/、>=、<=等
     * <pre>
     * StrUtil.getNextOperator("flightDynamic_ATOT-flightPlan_STFT+15", "flightDynamic_ATOT") = "-"
     * StrUtil.getNextOperator("flightDynamic>=ATOT-flightPlan_STFT", "flightDynamic_ATOT") = ">="
     * </pre>
     *
     * @param expression 被查找的字符串
     * @param objectName 对象
     * @return 对象后的下一个连接符
     */
    public static String getNextOperator(CharSequence expression, CharSequence objectName) {
        //去除空格
        final String str = expression.toString().replace(" ","");
        //分隔符:当前对象+连接符,上面例子是flightDynamic_ATOT-
        final String sep = objectName.toString();

        //切割字符串所在位置下标
        final int pos = str.indexOf(sep);
        if (INDEX_NOT_FOUND == pos || (expression.length() - 1) == pos) {
            return EMPTY;
        }

        //从sep位置开始往后遍历截取,以获取下一个对象或固定值
        String str2 = str.substring(pos + sep.length(), str.length());
        String tempStr = "";
        for (int i = 0; i < str2.length(); i++) {
            char c = str2.charAt(i);
            //如果是数字或数据项时一直累加,拼接成完整对象,如:flightPlan_STFT
            if (">=、<=、>、<、==、!=、+、-、*、/、|、&".contains(String.valueOf(c))){
                tempStr += c;
            }else{
                break;
            }
        }
        return tempStr;
    }

    /**
     * 查询当前对象连接符后的下一个对象或固定值
     * 注:只适用于左、右侧表达式里对象出现一次的情况,如a+b+b=d中a作为左侧表达式只出现一次,a+b+a+c=d不适用,目前一般也没这种规则
     * <pre>
     * StrUtil.getNextObject("flightDynamic_ATOT-flightPlan_STFT+15", "flightDynamic_ATOT") = "flightPlan_STFT"
     * StrUtil.getNextObject("flightDynamic_ATOT+15-flightPlan_STFT", "flightDynamic_ATOT") = "15"
     * </pre>
     * @param expression 表达式:如(flightDynamic_ATOT-flightPlan_STFT+15)
     * @param objectName 当前对象,对于上面例子是flightDynamic_ATOT
     * @return flightPlan_STFT
     */
    public static String getNextObject(CharSequence expression, CharSequence objectName) {
        if (isEmpty(expression)) {
            return null == expression ? null : expression.toString();
        }
        if (objectName == null) {
            return EMPTY;
        }
        final String str = expression.toString().replace(" ","");
        String nextOperator = getNextOperator(expression, objectName);
        //分隔符:当前对象+连接符
        final String sep = objectName.toString() + nextOperator;

        //切割字符串所在位置下标
        final int pos = str.indexOf(sep);
        if (INDEX_NOT_FOUND == pos || (expression.length() - 1) == pos) {
            return EMPTY;
        }

        //从sep位置开始往后遍历截取,以获取下一个对象或固定值
        String str2 = str.substring(pos + sep.length(), str.length());
        String tempStr = "";
        for (int i = 0; i < str2.length(); i++) {
            char c = str2.charAt(i);
            //如果是数字或数据项时或时间时一直累加,拼接成完整对象,如:flightPlan_STFT、DroolsUtil.bjDate
            if (Character.isLetterOrDigit(c) || '_'==c || '.'==c) {
                tempStr += c;
            }else{
                break;
            }
        }
        return tempStr;
    }

    /**
     * 检查字符串是否都为数字组成
     * @param str
     * @return
     */
    public static boolean isNumeric(String str){
        return CharSequenceUtil.isNumeric(str);
    }

    /**
     * 校验是否是日期字符串
     * @param strDate
     * @return
     */
    public static boolean isValidDate(String strDate) {
        Boolean flag = null;
        //校验yyyyMMddHHmmss格式日期
        try {
            SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmss");
            Date date = format.parse(strDate);
            flag = true;
            return flag;
        } catch (Exception e) {
            // 如果throw java.text.ParseException或者NullPointerException，就说明格式不对
            flag = false;
        }

        //校验yyyy-MM-dd HH:mm:ss格式日期
        try {
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date date = format.parse(strDate);
            flag = true;
            return flag;
        } catch (Exception e) {
            // 如果throw java.text.ParseException或者NullPointerException，就说明格式不对
            flag = false;
        }

        return flag;
    }

    /**
     * 校验是否是北京时间或UTC时间
     * @param strDate
     * @return
     */
    public static boolean isBjOrUTCDate(String strDate) {
        Boolean flag = false;
        //自定义的北京时间、UTC时间也算时间格式
        if(strDate.contains("DroolsUtil.bjDate") || strDate.contains("DroolsUtil.utcDate")){
            flag = true;
            return flag;
        }

        return flag;
    }

    /**
     * 去掉指定后缀
     * @param expression
     * @param str
     * @return
     */
    public static String removePrefix(CharSequence expression, CharSequence str) {
        return CharSequenceUtil.removePrefix(expression, str);
    }

    /**
     * 去掉指定后缀
     * @param expression
     * @param str
     * @return
     */
    public static String removeSuffix(CharSequence expression, CharSequence str) {
        return CharSequenceUtil.removeSuffix(expression, str);
    }

    /**
     * 去除字符串左右指定字符
     * @param expression
     * @param leftStr
     * @param rightStr
     * @return
     */
    public static String removeLeftAndRightStr(CharSequence expression, CharSequence leftStr, CharSequence rightStr) {
        String res1 = CharSequenceUtil.removePrefix(expression, leftStr);
        while (res1.startsWith(leftStr.toString())){
            res1 = CharSequenceUtil.removePrefix(res1, leftStr);
        }
        res1 = CharSequenceUtil.removeSuffix(res1, rightStr);
        while (res1.endsWith(rightStr.toString())){
            res1 = CharSequenceUtil.removeSuffix(res1, rightStr);
        }
        return res1;
    }

    /**
     * 去除字符串左指定字符
     * @param expression
     * @param leftStr
     * @return
     */
    public static String removeLeft(CharSequence expression, CharSequence leftStr) {
        String res1 = CharSequenceUtil.removePrefix(expression, leftStr);
        while (res1.startsWith(leftStr.toString())){
            res1 = CharSequenceUtil.removePrefix(res1, leftStr);
        }
        return res1;
    }

    /**
     * 去除字符串右指定字符
     * @param expression
     * @param rightStr
     * @return
     */
    public static String removeRightStr(CharSequence expression, CharSequence rightStr) {
        String res1 = CharSequenceUtil.removeSuffix(expression, rightStr);
        while (res1.endsWith(rightStr.toString())){
            res1 = CharSequenceUtil.removeSuffix(res1, rightStr);
        }
        return res1;
    }

    /**
     * 查找指定字符串是否包含指定字符串列表中的任意一个字符串，如果包含返回找到的第一个字符串
     * str:a,b,c,d testStrs:a,f -> true
     *
     * @param str 指定字符串
     * @param testStrs 需要检查的字符串数组
     * @return 被包含的第一个字符串
     * @since 3.2.0
     */
    public static boolean containsAny(CharSequence str, CharSequence... testStrs) {
        return CharSequenceUtil.containsAny(str, testStrs);
    }

    /**
     * 将数据库中的blob类型转换为java中的String类型
     * @param blob
     * @return
     */
    public static String convertBlobToString(Blob blob){
        String result = null;
        try {

            if(blob != null){
                ByteArrayInputStream bis=(ByteArrayInputStream) blob.getBinaryStream();
                byte[]bytes_data=new byte[bis.available()];
                bis.read(bytes_data,0,bytes_data.length);
                result=new String(bytes_data);
            }
            System.out.println(result);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }



    public static void main(String[] args) {
        //test：subNextChar
        //System.out.println(subNextChar("(flightDynamic_ATOT+flightPlan_STFT+15)", "_ATOT"));

        //test：getNextOperator
        /*System.out.println(getNextOperator("flightDynamic_ATOT+flightPlan_STFT+15", "flightDynamic_ATOT"));
        System.out.println(getNextOperator("flightDynamic_ATOT-flightPlan_STFT+15", "flightDynamic_ATOT"));
        System.out.println(getNextOperator("flightDynamic_ATOT*flightPlan_STFT+15", "flightDynamic_ATOT"));
        System.out.println(getNextOperator("flightDynamic_ATOT/flightPlan_STFT+15", "flightDynamic_ATOT"));
        System.out.println(getNextOperator("flightDynamic_ATOT>=flightPlan_STFT", "flightDynamic_ATOT"));
        System.out.println(getNextOperator("flightDynamic_ATOT<=flightPlan_STFT", "flightDynamic_ATOT"));
        System.out.println(getNextOperator("flightDynamic_ATOT==flightPlan_STFT", "flightDynamic_ATOT"));
        System.out.println(getNextOperator("flightDynamic_ATOT!=flightPlan_STFT-543+5435", "flightDynamic_ATOT"));*/

        //test：getNextObject
        //System.out.println(getNextObject("(flightDynamic_ATOT-flightPlan_STFT+15)", "flightDynamic_ATOT"));
        //System.out.println(getNextObject("(flightDynamic_ATOT+15+567-flightPlan_STFT>=76577+878)", "flightPlan_STFT"));
        //System.out.println(getNextObject("(flightDynamic_ATOT+15+flightDynamic_ATOT-flightPlan_STFT*76577+878)", "flightDynamic_ATOT"));
        //System.out.println(getNextObject("flightDynamic_ATOT+15-flightPlan_STFT", "15"));
        //System.out.println(getNextObject("flightDynamic_ATOT+15-flight_Plan_STFT", "15"));

        /*String[] arr = "4324+3432432-4324*756/55".split("\\+|-|\\*|/");
        System.out.println(Arrays.toString(arr));
        System.out.println(isValidDate("98462"));*/
        //System.out.println(removePrefix("(21","("));
        //System.out.println(removeLeftAndRightStr("(2()1)","(", ")"));

        //System.out.println(containsAny(">=",">","<"));

        /*System.out.println(removeRightStr("432424324+","+"));


        String str1 ="test_a+b";
        String  desStr1=str1.replaceAll("test_a"+"(?!a-z|)", "obj.params(\"test_a\"");
        System.out.println("处理前str1："+str1);
        System.out.println("处理后desStr1："+desStr1);*/
        /*String str = "test_a_b+test_a";
        String regex = "\\b" + "test_a" + "\\b";
        System.out.println(str.replaceAll(regex, "obj.params(\"test_a\")"));*/

        System.out.println(isValidDate("2024-04-16 11:00:00"));

    }

    /**
     * 将双引号转换为单引号
     * @param result
     * @return
     */
    public static String convertDoubleQuotesToOne(String result){
        return result.replace("\"\"","");
    }

}
