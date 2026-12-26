
package com.example.usermanagement.service;

import com.example.usermanagement.entity.User;
import com.example.usermanagement.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    // Get all users
    public List<User> getAllUsers() {
        return userMapper.findAll();
    }

    // Get user by ID
    public User getUserById(Long id) {
        return userMapper.findById(id);
    }

    // Add a new user
    public int addUser(User user) {
        return userMapper.insert(user);
    }

    // Update user
    public int updateUser(User user) {
        return userMapper.update(user);
    }

    // Delete user
    public int deleteUser(Long id) {
        return userMapper.deleteById(id);
    }
}
