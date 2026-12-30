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
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@Path("/users")
public class 用户资源 {
    private static final List<String> 用户列名 = List.of("name", "first_name", "last_name", "email", "address");

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public static Response 获取所有用户() {
        String 查询语句 = "SELECT * FROM users";

        List<Map<String, Object>> 用户列表 = 数据库工具.查询(查询语句, 用户列名);

        return Response.status(200).entity(JSON工具.序列化(用户列表)).build();
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    public Response 创建用户(String 请求体) {
        JsonReader 读取器 = Json.createReader(new StringReader(请求体));
        JsonObject 请求对象 = 读取器.readObject();

        String 用户名 = JSON工具.读取字段(请求对象, "name");
        if (用户名 == null) return Response.status(400).entity("请输入用户名").build();

        String 名 = JSON工具.读取字段(请求对象, "first_name");
        if (名 == null) return Response.status(400).entity("请输入名").build();

        String 姓 = JSON工具.读取字段(请求对象, "last_name");
        if (姓 == null) return Response.status(400).entity("请输入姓").build();

        String 电子邮箱 = JSON工具.读取字段(请求对象, "email");
        if (电子邮箱 == null) 电子邮箱 = "";
        String 地址 = JSON工具.读取字段(请求对象, "address");
        if (地址 == null) 地址 = "";

        Map<String, Object> 已有用户 = 数据库工具.查询单条记录("users", 用户列名, "name", "users");
        if (已有用户 != null) {
            return Response.status(400).entity("该用户名已存在").build();
        }

        String 执行语句 = """
                INSERT INTO users(name, first_name, last_name, email, address)
                VALUES
                (?, ?, ?, ?, ?)
                """;
        List<Object> 参数列表 = List.of(用户名, 名, 姓, 电子邮箱, 地址);

        数据库工具.执行更新(执行语句, 参数列表);

        return Response.status(201).entity("创建成功").build();
    }

    @GET
    @Path("/{id}")
    public Response 查询用户(@PathParam("id") String 用户标识) throws SQLException {
        Map<String, Object> 用户 = 数据库工具.查询单条记录("users", 用户列名, "name", 用户标识);
        if (用户 == null) {
            return Response.status(404).entity("未找到该用户").build();
        }

        return Response.status(200).entity(JSON工具.序列化(用户)).type(MediaType.APPLICATION_JSON).build();
    }

    @DELETE
    @Path("/{id}")
    public Response 删除用户(@PathParam("id") String 用户标识) throws SQLException {
        Map<String, Object> 用户 = 数据库工具.查询单条记录("users", 用户列名, "name", 用户标识);
        if (用户 == null) {
            return Response.status(404).entity("未找到该用户").build();
        }

        String 执行语句 = """
                DELETE FROM users
                    WHERE name = ?
                """;

        List<Object> 删除参数 = List.of(用户标识);
        数据库工具.执行更新(执行语句, 删除参数);
        return Response.status(200).entity("操作成功").type(MediaType.APPLICATION_JSON).build();
    }

}
