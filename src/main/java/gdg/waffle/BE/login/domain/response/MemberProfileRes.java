package gdg.waffle.BE.login.domain.response;

import gdg.waffle.BE.login.domain.request.Member;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class MemberProfileRes {

    private Long id;                     // 회원 ID
    private String loginId;              // 로그인 아이디
    private String name;                 // 이름
    private String nickName;             // 닉네임
    private LocalDate birth;             // 생년월일
    private String phone;                // 전화번호
    private String email;                // 이메일
    private String address;              // 도로명 주소
    private String detailAddress;        // 상세 주소
    private Member.Role roles;          // 권한 (USER, ADMIN 등)
    private String status;               // 상태 (ACTIVE, DORMANT, BANNED, DELETED)
    private LocalDateTime registrationDate; // 가입 일자
    private LocalDateTime lastModified;      // 마지막 수정 일자

    // 엔티티에서 바로 만들고 싶을 때용 (원하면 나중에 쓰면 됨)
    public static MemberProfileRes from(Member member) {
        return MemberProfileRes.builder()
                .id(member.getId())
                .loginId(member.getLoginId())
                .name(member.getName())
                .nickName(member.getNickName())
                .birth(member.getBirth())
                .phone(member.getPhone())
                .email(member.getEmail())
                .address(member.getAddress())
                .detailAddress(member.getDetailAddress())
                .roles(member.getRole())
                .status(member.getStatus().name())
                .registrationDate(member.getRegistrationDate())
                .lastModified(member.getLastLoginAt())
                .build();
    }
}