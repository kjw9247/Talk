import ReactDOM from "react-dom/client";
import App from "./App";
import { BrowserRouter } from "react-router-dom";
import axios from "axios";

const root = ReactDOM.createRoot(document.getElementById("root"));

//모든 api요청에서 토큰을 세팅해줘야 한다.
//이 때 프론트 엔드에서는 인터셉트를 활용합니다.
//axios요청을 보내는 모든 요청을 인터셉트 해서 index.js에서 토큰을 세팅해 주면 된다
axios.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem("token");
    if (token) {
      config.headers["Authorization"] = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    if (error.response?.status === 403) {
      console.log("403에러 발생함.");
      return;
    }
    //인터셉터를 무시하고 사용자의 본래 요청인 화면으로 라우팅하는 코드임
    return Promise.reject(error);
  }
);

root.render(
  <>
    <BrowserRouter>
      <App />
    </BrowserRouter>
  </>
);
