package cn.chenjiong.example.consumer;

import cn.chenjiong.example.common.model.User;
import cn.chenjiong.example.common.service.UserService;
import cn.chenjiong.jcrpc.config.RpcConfig;
import cn.chenjiong.jcrpc.proxy.ServiceProxy;
import cn.chenjiong.jcrpc.proxy.ServiceProxyFactory;
import cn.chenjiong.jcrpc.utils.ConfigUtils;

/**
 * 简易服务消费者示例
 *
 * @author <a href="https://github.com/liyupi">程序员鱼皮</a>
 * @learn <a href="https://codefather.cn">编程宝典</a>
 * @from <a href="https://yupi.icu">编程导航知识星球</a>
 */
public class ConsumerExample {

    public static void main(String[] args) {
        // 获取代理
//        UserService userService = ServiceProxyFactory.getMockProxy(UserService.class);
        UserService userService = ServiceProxyFactory.getProxy(UserService.class);
        User user = new User();
        user.setName("yupi");
        // 调用
        User newUser = userService.getUser(user);

        if (newUser != null) {
            System.out.println(newUser.getName());
        } else {
            System.out.println("user == null");
        }

        userService.getUser(user);
        userService.getUser(user);

//        long number = userService.getNumber();
//        System.out.println(number);
    }

}
