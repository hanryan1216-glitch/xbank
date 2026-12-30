package com.xbank.card.common;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class 数据库工具 {
    public static List<Map<String, Object>> 查询(String 查询语句, List<String> 列名列表) {

        String 连接地址 = 数据库配置.连接地址;
        String 用户名 = 数据库配置.数据库用户名;
        String 密码 = 数据库配置.数据库密码;

        Connection 连接 = null;
        Statement 语句 = null;
        ResultSet 结果集 = null;

        List<Map<String, Object>> 查询结果 = new ArrayList<>();

        try {
            Class.forName("org.postgresql.Driver");

            连接 = DriverManager.getConnection(连接地址, 用户名, 密码);

            语句 = 连接.createStatement();

            结果集 = 语句.executeQuery(查询语句);

            while (结果集.next()) {
                Map<String, Object> 记录 = new HashMap<>();
                for (String 列名: 列名列表) {
                    记录.put(列名, 结果集.getObject(列名));
                }
                查询结果.add(记录);
            }

            return 查询结果;

        } catch (Exception 异常) {
            异常.printStackTrace();
            return null;
        } finally {
            if (结果集 != null) {
                try {
                    结果集.close();
                } catch(SQLException 关闭异常) {
                    关闭异常.printStackTrace();
                }
            }

            if (语句 != null) {
                try {
                    语句.close();
                } catch(SQLException 关闭异常) {
                    关闭异常.printStackTrace();
                }
            }

            if (连接 != null) {
                try {
                    连接.close();
                } catch(SQLException 关闭异常) {
                    关闭异常.printStackTrace();
                }
            }
        }
    }

    public static Map<String, Object> 查询单条记录(String 表名,List<String> 列名列表, String 条件列名, Object 条件值) {

        String 查询语句 = String.format("""
                SELECT * FROM %s
                WHERE %s = ?
                """, 表名, 条件列名);

            Connection 连接 = null;
            PreparedStatement 语句 = null;
            try {
                Class.forName("org.postgresql.Driver");

                连接 = DriverManager.getConnection(数据库配置.连接地址, 数据库配置.数据库用户名, 数据库配置.数据库密码);
                语句 = 连接.prepareStatement(查询语句);
                语句.setObject(1, 条件值);
                ResultSet 结果集 = 语句.executeQuery();

                if (!结果集.next()) return null;
                Map<String, Object> 字段映射 = new HashMap<>();

                for (String 列名: 列名列表) {
                    字段映射.put(列名, 结果集.getObject(列名));
                }
                return 字段映射;
            } catch (SQLException 异常) {
                throw new RuntimeException(异常);
            } catch (ClassNotFoundException 异常) {
                throw new RuntimeException(异常);
            } finally {
                if (语句 != null) {
                    try {
                        语句.close();
                    } catch (SQLException 异常) {
                        异常.printStackTrace();
                    }

                }

                if (连接 != null) {
                    try {
                        连接.close();
                    } catch (SQLException 异常) {
                        异常.printStackTrace();
                    }
                }
            }

    }

    public static void 执行更新(String 执行语句, List<Object> 参数列表) {
        Connection 连接 = null;
        PreparedStatement 语句 = null;
        try {
            Class.forName("org.postgresql.Driver");

            连接 = DriverManager.getConnection(数据库配置.连接地址, 数据库配置.数据库用户名, 数据库配置.数据库密码);
            语句 = 连接.prepareStatement(执行语句);

            for (int 索引 = 1; 索引 <= 参数列表.size(); ++索引) {
                语句.setObject(索引, 参数列表.get(索引 - 1));
            }

            语句.executeUpdate();
        } catch (SQLException 异常) {
            throw new RuntimeException(异常);
        } catch (ClassNotFoundException 异常) {
            throw new RuntimeException(异常);
        } finally {
            if (语句 != null) {
                try {
                    语句.close();
                } catch (SQLException 异常) {
                    异常.printStackTrace();
                }

            }

            if (连接 != null) {
                try {
                    连接.close();
                } catch (SQLException 异常) {
                    异常.printStackTrace();
                }
            }
        }
    }
}
