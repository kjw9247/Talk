import { useEffect, useState } from "react"
import Footer from "../include/Footer"
import Header from "../include/Header"
import axios from "axios"

const HomePage = ({isTokenExpired}) => {
  const [books, setBooks] = useState([])
  const [query, setQuery] = useState('파이썬')
  const bookList = async() => {
    const params = {
      'target': 'title',
      'query': query,
      'page':1,
      'size': 6
    }
    console.log(params);
    try {
      const res = await axios({
        method: 'get', 
        url: 'https://dapi.kakao.com/v3/search/book',
        headers: {
          'Authorization': 'KakaoAK 5b500ca7bd3e4c9026426d1d3ad0d9d1'
        },
        params: params
      })
      //console.log(res.data.documents);
      //console.log(res.data.meta);
      //console.log(res.data.meta.total_count);
      //console.log(res.data.meta.is_end);
      //const total = res.data.meta.total_count
      //const isEnd = res.data.meta.is_end
      //const pageNumber = Math.ceil(total/6)
      //console.log(isEnd);
      //console.log(pageNumber);
      setBooks(res.data.documents)
    } catch (error) {
      console.error("도서정보 조회 실패", error);
    }    
  }//end of bookList
  const bookSearch = () => {
    setQuery(document.querySelector("#query").value)
    bookList()
    books.map((book)=>{
      console.log(book);
    })
  }//end of bookSearch
  const handleQuery = (value) => {
    setQuery(value)
  }
  useEffect(()=> {
    console.log('effect');
    bookList()
  },[query])
  return (
    <>
      <Header isTokenExpired={isTokenExpired} />
      <div className="row mt-5 justify-content-end">
        <div className="col-6 col-md-4">
          <form name="frm">
            <div className="input-group">
              <input type="text" id="query" onChange={(e)=> handleQuery(e.target.value)} className="form-control" />
              <button type="button" onClick={bookSearch} className="btn btn-success">검색</button>
            </div>
          </form>
        </div>
      </div>
      <hr />
      <div className="row">
        {books.map((book, index) => (
          <div className="col-6 col-md-4 col-lg-2" key={index}>
            <div className="card my-2">
              <div className="card-body text-center">
                <img src={book.thumbnail} index="{{@index}}" alt="도서이미지" style={{"cursor":"pointer", "width":"80%"}} />
                <div className="ellipsis mt-2">{book.title}</div>
              </div>
              <div className="card-footer text-center" style={{"font-size":"0.9rem"}}>
                {book.price}
              <span className="cart ms-3" book="{{book @this}}" style={{"cursor":"pointer", "color":"green"}}>CART</span>
              </div>
            </div>
          </div>
        ))}
      </div>
      <Footer />
    </>
  )
}

export default HomePage