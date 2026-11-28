package cn.scuec.icpc.security;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SessionUser implements Serializable {
    private Long userId;
    private String username;
    private String realName;
    private Role role;
    private Long memberId;
}
