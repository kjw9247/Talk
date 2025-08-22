import ReactDOM from 'react-dom/client';
import App from './App';
import { BrowserRouter } from 'react-router-dom';

const root = ReactDOM.createRoot(document.getElementById('root'));

//모든 api요청에서 토큰을 세팅해줘야 한다.
//이 때 프론트 엔드에서는 인터셉트를 활용합니다. 
//axios요청을 보내는 모든 요청을 인터셉트 해서 index.js에서 토큰을 세팅해 주면 된다


root.render(
  <>
    <BrowserRouter>
      <App />
    </BrowserRouter>
  </>
);
