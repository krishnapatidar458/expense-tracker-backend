package com.expense.AuthService.services.serviceImpl;

import com.expense.AuthService.dtos.UserInfoDTO;
import com.expense.AuthService.entities.UserInfo;
import com.expense.AuthService.repository.UserInfoRepository;
import com.expense.AuthService.services.CustomUserDetails;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Objects;
import java.util.UUID;

@Data
@AllArgsConstructor
@Component
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private final UserInfoRepository userInfoRepository;
    @Autowired
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserInfo user = userInfoRepository.findByUsername(username);
        if (user == null)
            throw new UsernameNotFoundException("Could not found user...?");

        return new CustomUserDetails(user);
    }

    public UserInfo checkIfUserAlreadyExist(UserInfoDTO userInfoDTO){
        return userInfoRepository.findByUsername(userInfoDTO.getUsername());
    }

    public Boolean signUpUser(UserInfoDTO userInfoDTO){
        userInfoDTO.setPassword(passwordEncoder.encode(userInfoDTO.getPassword()));
        if(Objects.nonNull(checkIfUserAlreadyExist(userInfoDTO))){
            return false;
        }
        String userId = UUID.randomUUID().toString();
        userInfoRepository.save(new UserInfo(userId,userInfoDTO.getUsername(),
                userInfoDTO.getPassword(), new HashSet<>()));

        return true;
    }
}
