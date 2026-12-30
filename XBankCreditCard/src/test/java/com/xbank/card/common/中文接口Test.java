package com.xbank.card.common;

import com.xbank.card.信用卡状态;
import com.xbank.card.信用卡资源;
import com.xbank.card.用户资源;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import java.math.BigDecimal;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class 中文接口Test {
    @Test
    void 读取整数额度和小数利率() {
        JsonObject 请求对象 = Json.createObjectBuilder()
                .add("creditlimit", 5000)
                .add("apr", new BigDecimal("19.99"))
                .add("balance", 0)
                .add("statementdate", 3)
                .build();
        assertEquals(new BigDecimal("5000"), JSON工具.读取十进制数(请求对象, "creditlimit"));
        assertEquals(new BigDecimal("19.99"), JSON工具.读取十进制数(请求对象, "apr"));
        assertEquals(0L, JSON工具.读取字段值(请求对象, "balance"));
        assertEquals(3L, JSON工具.读取字段值(请求对象, "statementdate"));
    }

    @Test
    void 缺少必填字段时返回中文提示() {
        Response 用户响应 = new 用户资源().创建用户("{}");
        assertEquals(400, 用户响应.getStatus());
        assertEquals("请输入用户名", 用户响应.getEntity());

        Response 信用卡响应 = new 信用卡资源().创建信用卡("{}");
        assertEquals(400, 信用卡响应.getStatus());
        assertEquals("请输入卡号", 信用卡响应.getEntity());
    }

    @Test
    void 保持原有状态代码() {
        assertEquals("ACTIVE", 信用卡状态.正常.获取代码());
        assertEquals("FROZEN", 信用卡状态.已冻结.获取代码());
        assertEquals("STOLEN", 信用卡状态.已被盗.获取代码());
        for (信用卡状态 状态 : 信用卡状态.values()) {
            assertEquals(状态, 信用卡状态.根据代码获取(状态.获取代码()));
        }
    }
}
