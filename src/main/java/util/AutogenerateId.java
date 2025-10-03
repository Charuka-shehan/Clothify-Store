package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AutogenerateId {


    public static String autoGenerateUserId(Connection connection , String role){

        String newUserId;

        try {
            String prefix = role.equals("OWNER") ? "OW" : "EMP";
            PreparedStatement preparedStatement = connection.prepareStatement("select id from users where id like ? order by id desc limit 1");
            preparedStatement.setString(1,prefix +"%");

            ResultSet  resultSet = preparedStatement.executeQuery();

            if (resultSet.next()){
                String lastUserId = resultSet.getString(1);
                int num = Integer.parseInt(lastUserId.replaceAll("\\D", ""));
                num++;
                newUserId = String.format("%s%03d",prefix, num);
            }else{
                newUserId = String.format("%s%03d", prefix, 1);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return newUserId;
    }

    public static String autoGenerateSupplierId(Connection connection){
        String newSupId;

        try {

            PreparedStatement preparedStatement = connection.prepareStatement("select id from suppliers order by id desc limit 1");
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()){
                String lastSupId = resultSet.getString(1);
                int num = Integer.parseInt(lastSupId.replaceAll("\\D",""));
                num++;
                newSupId = String.format("SUP%03d",num);
            }else {
                newSupId = String.format("SUP%03d",1);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return newSupId;
    }

    public static String autoGenerateOrderId(Connection connection){
        String newOrdId;

        try {

            PreparedStatement preparedStatement = connection.prepareStatement("select id from orders order by id desc limit 1");
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()){
                String lastOrdId = resultSet.getString(1);
                int num = Integer.parseInt(lastOrdId.replaceAll("\\D",""));
                num++;
                newOrdId = String.format("ORD%03d",num);
            }else {
                newOrdId = String.format("ORD%03d",1);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return newOrdId;
    }

    public static String autoGenerateProductId(Connection connection){
        String newPrdId;

        try {

            PreparedStatement preparedStatement = connection.prepareStatement("select id from inventory order by id desc limit 1");
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()){
                String lastPrdId = resultSet.getString(1);
                int num = Integer.parseInt(lastPrdId.replaceAll("\\D",""));
                num++;
                newPrdId = String.format("PRD%03d",num);
            }else {
                newPrdId = String.format("PRD%03d",1);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return newPrdId;
    }

}





