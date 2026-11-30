-- 기존 데이터베이스 확인 전용: 삭제 또는 생성하지 않는다.
USE process_quality;
SHOW TABLES;
SELECT * FROM department;
SELECT * FROM defect_type;
SELECT member_id,user_id,name,role,enabled FROM member;
-- 회원가입 후 실제 아이디로 바꿔서 아래 주석을 제거하고 실행한다.
-- UPDATE member SET role='ADMIN' WHERE user_id='your_actual_id';
