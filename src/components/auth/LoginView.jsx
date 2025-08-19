import { Link, useNavigate } from "react-router-dom"
import Header from "../include/Header"
import Footer from "../include/Footer"
import { useState } from "react"
import axios from "axios"

const LoginView = () => {   
    const navigate = useNavigate()
    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const handleEmail = (value) => {
        setEmail(value)
    }
    const handlePassword = (value) => {
        setPassword(value)
    }
    const handleLogin = async() => {
        // 사용자가 입력한 파라미터 값 - @RequestBody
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
            window.localStorage.setItem("token", res.data.token)
            // token에는 header, payload, signature
            // 토큰에서 payload영역에서 이메일 정보와 롤 정보는 수집이 가능하다
            // 아직 토큰에서 payload를 추출하는 코드가 없으므로 잠시 부활시킴
            window.localStorage.setItem("email", res.data.email)
        } catch (error) {
            console.error("로그인 실패 !!!", error);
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
                <input className="form-control" id="email" onChange={(e)=>{handleEmail(e.target.value)}} />
            </div>
            <div className="input-group">
                <div className="input-group-text">비밀번호</div>
                <input
                className="form-control"
                id="password"
                type="password"
                onChange={(e)=>{handlePassword(e.target.value)}}
                />
            </div>
            </form>
            <div className="my-3">
            <button onClick={handleLogin} type="button" className="btn btn-info w-100">
                로그인
            </button>
            </div>
            <div className="my-3">
            <button id="naver" type="button" className="btn btn-success w-100">Naver</button>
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