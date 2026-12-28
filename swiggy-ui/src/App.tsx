import { Routes, Route } from "react-router-dom";
import Home from "./pages/customer/Home/index";
import Search from "./pages/customer/Search/index";
import Help from "./pages/customer/Help/index";
import StaffLogin from "./pages/admin/StaffLogin";
import ProtectedRoute from "./components/common/ProtectedRoute";
function App() {
  return (
    <Routes>
      <Route path="/" element={<Home />} />
      <Route path="/search" element={<Search />} />
      <Route path="/help" element={<Help />} />
      <Route path="/staff/login" element={<StaffLogin />} />

      <Route element={<ProtectedRoute allowedRole="ADMIN" />}>
        <Route
          path="/admin/restaurants"
          element={<h1>Admin Restaurants Dashboard</h1>}
        />
      </Route>
    </Routes>
  );
}

export default App;
