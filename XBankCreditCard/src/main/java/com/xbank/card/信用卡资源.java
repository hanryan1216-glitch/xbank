package com.xbank.card;

import com.xbank.card.common.数据库工具;
import com.xbank.card.common.JSON工具;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.io.StringReader;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Path("/cards")
public class 信用卡资源 {
    private static final List<String> 信用卡列名 = List.of(
            "cardnum",
            "ownername",
            "cvv",
            "expiredate",
            "creditlimit",
            "apr",
            "statementdate",
            "graceperiod",
            "status",
            "balance");

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response 获取所有信用卡() {
        String 查询语句 = "SELECT * FROM cards";
        List<Map<String, Object>> 信用卡列表 = 数据库工具.查询(查询语句, 信用卡列名);
        return Response.status(200).entity(JSON工具.序列化(信用卡列表)).build();
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    public Response 创建信用卡(String 请求体) {
        JsonReader 读取器 = Json.createReader(new StringReader(请求体));
        JsonObject 请求对象 = 读取器.readObject();

        Long 卡号 = JSON工具.读取字段(请求对象, "cardnum");
        if (卡号 == null) return Response.status(400).entity("请输入卡号").build();

        Map<String, Object> 已有信用卡 = 数据库工具.查询单条记录("cards", 信用卡列名, "cardNum", 卡号);
        if (已有信用卡 != null) return Response.status(400).entity("该卡号已存在").build();

        String 持卡人姓名 = JSON工具.读取字段(请求对象, "ownername");
        if (持卡人姓名 == null) return Response.status(400).entity("请输入持卡人姓名").build();

        BigDecimal 信用额度 = JSON工具.读取十进制数(请求对象, "creditlimit");
        if (信用额度 == null) return Response.status(400).entity("请输入信用额度").build();

        BigDecimal 年利率 = JSON工具.读取十进制数(请求对象, "apr");
        if (年利率 == null) return Response.status(400).entity("请输入年利率").build();

        Random 随机数生成器 = new Random(卡号);
        int 安全码 = 100 + 随机数生成器.nextInt(900);

        LocalDate 到期日 = null;
        String 到期日文本 = JSON工具.读取字段(请求对象, "expiredate");
        if (到期日文本 == null) {
            到期日 = LocalDate.now().plusYears(10);
        } else {
            到期日 = LocalDate.parse(到期日文本);
        }

        Long 指定账单日 = JSON工具.读取字段(请求对象, "statementdate");
        int 账单日 = 指定账单日 == null ? LocalDate.now().getDayOfMonth() : Math.toIntExact(指定账单日);

        Long 宽限期数值 = JSON工具.读取字段(请求对象, "graceperiod");
        if (宽限期数值 == null) 宽限期数值 = 30L;
        Integer 宽限天数 = 宽限期数值.intValue();

        信用卡状态 卡片状态 = 信用卡状态.正常;
        String 状态代码 = JSON工具.读取字段(请求对象, "status");
        if (状态代码 != null) 卡片状态 = 信用卡状态.根据代码获取(状态代码);

        Long 余额 = JSON工具.读取字段(请求对象, "balance");
        if (余额 == null) 余额 = 0L;

        String 执行语句 = """
                INSERT INTO cards("cardnum","ownername","cvv","expiredate","creditlimit","apr","statementdate","graceperiod","status","balance")
                VALUES
                (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        List<Object> 参数列表 = List.of(卡号, 持卡人姓名, 安全码, 到期日, 信用额度, 年利率, 账单日, 宽限天数, 卡片状态.获取代码(), 余额);

        try {
            数据库工具.执行更新(执行语句, 参数列表);
        } catch (java.lang.RuntimeException 异常) {
            异常.printStackTrace();
            return Response.status(404).entity("请输入有效的持卡人用户名").build();
        }
        return Response.status(201).entity("创建成功").build();
    }

    @GET
    @Path("/{number}")
    public Response 按卡号查询信用卡(@PathParam("number") Long 卡号) throws SQLException {
        Map<String, Object> 信用卡 = 数据库工具.查询单条记录("cards", 信用卡列名, "cardnum", 卡号);
        if (信用卡 == null) {
            return Response.status(404).entity("未找到该信用卡").build();
        }

        return Response.status(200).entity(JSON工具.序列化(信用卡)).type(MediaType.APPLICATION_JSON).build();
    }

    @DELETE
    @Path("/{number}")
    public Response 按卡号删除信用卡(@PathParam("number") Long 卡号) throws SQLException {
        Map<String, Object> 信用卡 = 数据库工具.查询单条记录("cards", 信用卡列名, "cardnum", 卡号);
        if (信用卡 == null) {
            return Response.status(404).entity("未找到该信用卡").build();
        }

        String 执行语句 = """
                DELETE FROM cards
                    WHERE cardnum = ?
                """;

        List<Object> 删除参数 = List.of(卡号);
        数据库工具.执行更新(执行语句, 删除参数);
        return Response.status(200).entity("操作成功").type(MediaType.APPLICATION_JSON).build();
    }

    @PATCH
    @Path("/{number}")
    public Response 按卡号更新信用卡(@PathParam("number") Long 卡号, String 请求体) {
        Map<String, Object> 字段映射 = JSON工具.解析为映射(请求体);
        for (Map.Entry<String, Object> 字段 : 字段映射.entrySet()) {
            List<Object> 更新参数 = List.of(字段.getValue(), 卡号);
            String 更新语句 = String.format("""
                    UPDATE cards
                    SET %s = ?
                    WHERE cardnum = ?
                    """, 字段.getKey());
            数据库工具.执行更新(更新语句, 更新参数);
        }
        return Response.status(200).entity("操作成功").type(MediaType.APPLICATION_JSON).build();
    }

}
