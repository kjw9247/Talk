import React from 'react'
import { Navigate } from 'react-router-dom';
//이 프로젝트 멤버쉽 플랫폼이므로 인증이 없이는 입장이 불가하다.
const AuthProvider = ({children}) => {
  console.log('AuthProvider 경유');
  //토큰 확인하기
  //토큰을 확인하여 null인경우 로그인 화면으로 강제한다.
  const token = window.localStorage.getItem("token")
  //토큰 너 null이야?
  //네 - 로그인 화면으로 이동하시오. 
  //토큰값이 null이면 false이잖아. 토큰값이 null이면 로그인을 안했다.
  if(!token){
    console.log('token이 null일때');
    return <Navigate to="/" />
  }
  //토큰이 있다면(js에서 0이 아니면 모두 참)
  return children
}//end of AuthProvider
export default AuthProvider