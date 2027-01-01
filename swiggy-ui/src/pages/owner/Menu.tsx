import MenuManager from "../../components/owner/MenuManager";

import {
  getMenu,
  getCategories,
  createMenuItem,
  updateMenuItem,
  setItemAvailability,
} from "../../api/ownerApi";

export default function Menu() {
  return (
    <MenuManager
      fetchItems={getMenu}
      fetchCategories={getCategories}
      createItem={createMenuItem}
      updateItem={updateMenuItem}
      toggleAvailability={setItemAvailability}
    />
  );
}
