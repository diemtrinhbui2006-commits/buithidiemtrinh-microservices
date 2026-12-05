import { useState } from "react";
import { BrowserRouter } from "react-router-dom";
import AppRoutes from "./routes/AppRoutes";

export default function App() {
  const [selectedItems, setSelectedItems] = useState([]);

  return (
    <BrowserRouter>
      <AppRoutes
        selectedItems={selectedItems}
        setSelectedItems={setSelectedItems}
      />
    </BrowserRouter>
  );
}
