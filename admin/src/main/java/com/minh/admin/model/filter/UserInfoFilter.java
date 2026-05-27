package com.minh.admin.model.filter;

import com.minh.admin.data.vo.UserInfoVo;
import com.minh.model.ApiFilter;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.extern.log4j.Log4j2;

@Log4j2
@Setter
@Getter
@NoArgsConstructor
@ToString(callSuper = true)
public class UserInfoFilter extends ApiFilter<UserInfoVo> {

}
