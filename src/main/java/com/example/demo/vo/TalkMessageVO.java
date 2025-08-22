package com.example.demo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
// 사용자가 입력창에 메시지를 입력하면 ws를 통해서 메시지를 청취하고
// 청취하는 메시지에 포맷은 하나는 보낸 사람의 이메일과 또 하나는 메시지이다
// 그래서 프론트에서는 이것을 객체 리터럴로 처리한다
// const message = {"message": "내용", "senderEmail": "kiwi@hot.com"}
// 1. axios -> data 속성(post, put)으로 온다 -> 백엔드에서는 @RequestBody로 받아야함 (잘못 받는다면 401번에러 발생)
// 2. axios -> params - get, delete -> 백엔드에서는 @RequestParam으로 받음 (잘못 받는다면 401번에러 발생)
// model 패키지에 있는 클래스는 테이블 스키마가 된다 -> DDL - CREATE, DROP, ALTER
// vo패키지에 있는 클래스는 테이블 스키마와는 상관이 없다
// -> XXXReq.VO, XXXRes.VO.java
@Data // getter, setter 메서드를 작성하지 않아도 괜찮게 해준다
@NoArgsConstructor // 디폴트 생성자 옵션
@AllArgsConstructor // 모든 파라미터를 갖는 생성자 - 나올수 있는 생성자의 경우의 수가 4개
@Builder // 사용할지 안할지도 모를 생성자를 굳이 다 선언하지 말고 @Builder
public class TalkMessageVO {
    private String message;
    private String senderEmail;
}
