import { Link, useNavigate } from "react-router-dom"
import Header from "../include/Header"
import Footer from "../include/Footer"
import axios from "axios"
import { useState } from "react"
import { jwtDecode } from "jwt-decode"
//kiwi@hot.com 1234
//kang@hot.com 12345
const LoginView = () => {
    const navigate = useNavigate()
    const [email, setEmail] = useState()
    const [password, setPassword] = useState()   
    const handleEmail = (value) => {
        setEmail(value)
    }
    const handlePassword = (value) => {
        setPassword(value)
    }
    const handleLogin = async() => {
        const member = {
            email,
            password
        }
        try {
            const res = await axios({
                method: "post",
                url: "http://localhost:8000/member/doLogin",
                data: member
            })
            console.log(res);
            //아래서 토큰을 열어보면 payload부분에서 email정보 얻을 수 있음.
            const token = res.data.token 
            const role = jwtDecode(token).role
            console.log('role : '+role);
            //sub라는 변수에 이메일에 들어가 있다.
            const email = jwtDecode(token).sub
            console.log('email : '+email);
            window.localStorage.setItem("token", token)
            window.localStorage.setItem("name", res.data.name)
            window.localStorage.setItem("role", role)
            window.localStorage.setItem("email", email)
            navigate("/")
        } catch (error) {
            console.error("로그인 실패", error)
        }
    }
    const LoginNaver = () => {
        const naverUrl = "https://nid.naver.com/oauth2.0/authorize"
        const naverClientId = "YzotomfXq0ji6AFhSloY"
        const naverRedirectUrl = "http://localhost:3000/oauth/naver/redirect"
        try {
            // 네이버 인증 코드 가져오는 코드
            const auth_uri = `${naverUrl}?client_id=${naverClientId}&response_type=code&redirect_uri=${naverRedirectUrl}`
            // 위에 인가 코드를 받아오기 위한 요청 URL작성했다
            // 이 url을 마치 브라우저를 통해 요청하는 것처럼 처리한다 - location.href 이다
            // http프로토콜이므로 요청이 되자마자 연결이 끊어진다 - redirect_uri 작성함
            window.location.href = auth_uri
        } catch (error) {
            
        }
}
    return (
    <>
        <Header />
        <div className="row my-5 justify-content-center">
        <div className="col-8 col-md-6 col-lg-4">
            <h3 className="text-center mb-5">로그인</h3>
            <form id="frm" method="post">
            <div className="input-group my-2">
                <div className="input-group-text">이 메 일</div>
                <input className="form-control" id="email"
                autoComplete="current-email"
                onChange={(e)=>handleEmail(e.target.value)}/>
            </div>
            <div className="input-group">
                <div className="input-group-text">비밀번호</div>
                <input className="form-control" id="password" type="password"
                autoComplete="current-password"
                onChange={(e)=>handlePassword(e.target.value)}
                />
            </div>
            </form>
            <div className="my-3">
            <button onClick={handleLogin} type="button" className="btn btn-secondary w-100">로그인</button>
            </div>
            <div className="my-3">
            <button id="google" type="button" className="btn btn-primary w-100">Google</button>
            </div>
            <div className="my-3">
            <button id="kakao" type="button" className="btn btn-warning w-100">Kakao</button>
            </div>
            <div className="my-3">
            <button id="naver" onClick={LoginNaver} type="button" className="btn btn-success w-100">Naver</button>
            </div>
            <div className="text-end mt-3">
                <Link to="/join">회원가입</Link>
            </div>
        </div>
        </div>
        <Footer />
    </>
  )
}

export default LoginView