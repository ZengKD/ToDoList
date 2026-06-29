package com.todo.system.service;

import com.todo.system.dto.LoginDTO;
import com.todo.system.dto.RegisterDTO;
import com.todo.system.vo.LoginVO;
import com.todo.system.vo.UserVO;

public interface UserService {
    UserVO register(RegisterDTO registerDTO);
    LoginVO login(LoginDTO loginDTO);
    UserVO getUserInfo();
}
