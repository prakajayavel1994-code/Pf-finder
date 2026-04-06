import { useEffect } from "react";
import { useNavigate } from "react-router-dom";

const Index = () => {
  const navigate = useNavigate();

  useEffect(() => {
    const token = localStorage.getItem("token");
    navigate(token ? "/dashboard" : "/login");
  }, [navigate]);

  return null;
};

export default Index;
