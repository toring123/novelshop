package com.trinh.novelshop.mapper;

import com.trinh.novelshop.dto.response.UserProfileResponse;
import com.trinh.novelshop.model.security.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserProfileResponse toUserProfileResponse(User user);
}
