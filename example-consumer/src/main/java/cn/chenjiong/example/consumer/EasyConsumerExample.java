package cn.chenjiong.example.consumer;

import cn.chenjiong.example.common.model.User;
import cn.chenjiong.example.common.service.UserService;
import cn.chenjiong.jcrpc.proxy.ServiceProxyFactory;

public class EasyConsumerExample {
    public static void main(String[] args) {
        // 静态代理
//        UserServiceProxy userServiceProxy = new UserServiceProxy();

        // 动态代理
        UserService userService = ServiceProxyFactory.getProxy(UserService.class);

        User user = User.builder()
                        .name("chenjiong")
                        .build();
        System.out.println(userService.getUser(user));
    }
}
