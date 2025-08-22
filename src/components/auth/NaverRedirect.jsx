import axios from 'axios';
import React, { useEffect } from 'react'
import { useNavigate } from 'react-router-dom';

const NaverRedirect = () => {
  const navigate = useNavigate()
  const code = new URL(window.location.href).searchParams.get('code')
  console.log(code);
  useEffect(()=> {
    const naverLogin = async() => {
      // 8000번 서버에 요청하기
      // access_token을 서버에서 받아와야 한다.
      const resCode = {
        code: code
      }
      const res = await axios({
        method: "post", // Data -> @RequestBody, @RequestParam - Bad Request
        url: "http://localhost:8000/member/naver/doLogin",
        data: resCode
      })
      console.log(res.data); // @ResponseEntity -> insert , res.data;
      const token = res.data.token
      window.localStorage.setItem("token", token)
      // 홈 화면으로 리다이렉트 하자
      navigate("/") // -> HomePage.jsx
    }
    naverLogin();
  }, [])
  // 리액트 컴포넌트가 화면을 처리하기도 하지만 화면의 역할을 배제할 수도 있다
  // 나는 그냥 함수여도 괜찮은 컴포넌트
  return (
    <div>Naver Login Loading...</div>
  )
}

export default NaverRedirect