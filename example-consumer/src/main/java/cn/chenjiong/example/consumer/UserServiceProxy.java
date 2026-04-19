package cn.chenjiong.example.consumer;

import cn.chenjiong.example.common.model.User;
import cn.chenjiong.example.common.service.UserService;
import cn.chenjiong.jcrpc.model.RpcRequest;
import cn.chenjiong.jcrpc.model.RpcResponse;
import cn.chenjiong.jcrpc.serializer.JDKSerializer;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;

/**
 * 静态代理
 */
public class UserServiceProxy implements UserService {
    @Override
    public User getUser(User user) {
        // 指定序列化器
        JDKSerializer serializer = new JDKSerializer();

        // 发请求
        RpcRequest rpcRequest = RpcRequest.builder()
                .serviceName(UserService.class.getName())
                .methodName("getUser")
                .parameterTypes(new Class[]{User.class})
                .args(new Object[]{user})
                .build();

        try {
            byte[] bodyBytes = serializer.serialize(rpcRequest);
            byte[] result;
            try (HttpResponse httpResponse = HttpRequest.post("http://localhost:8080")
                    .body(bodyBytes)
                    .execute()) {
                result = httpResponse.bodyBytes();
            }
            RpcResponse rpcResponse = serializer.deserialize(result, RpcResponse.class);
            return (User) rpcResponse.getData();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}
