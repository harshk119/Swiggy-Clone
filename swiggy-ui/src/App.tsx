import { Routes, Route } from "react-router-dom";
import Home from "./pages/customer/Home/index";
import Search from "./pages/customer/Search/index";
import Help from "./pages/customer/Help/index";
function App() {
  return (
    <Routes>
      <Route path="/" element={<Home />} />
      <Route path="/search" element={<Search />} />
      <Route path="/help" element={<Help />} />
    </Routes>
  );
}

export default App;
