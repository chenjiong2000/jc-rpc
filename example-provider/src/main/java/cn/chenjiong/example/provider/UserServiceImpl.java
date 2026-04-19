package cn.chenjiong.example.provider;


import cn.chenjiong.example.common.model.User;
import cn.chenjiong.example.common.service.UserService;

public class UserServiceImpl implements UserService {
    @Override
    public User getUser(User user) {
        System.out.println("用户名：" + user.getName());
        return user;
    }
}
