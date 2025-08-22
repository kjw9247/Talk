import React from 'react'

const Error403 = () => (
  <div style={{ textAlign: 'center', marginTop: 100 }}>
    <h1>403 Forbidden</h1>
    <p>접근 권한이 없습니다.</p>
    <a href="/login">로그인 페이지로</a>
  </div>
);
export default Error403;