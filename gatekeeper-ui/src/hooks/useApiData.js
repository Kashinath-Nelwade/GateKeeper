import { useCallback, useEffect, useState } from "react";
import { useApp } from "../AppContext";

// Loads a GET endpoint. data is null until the first successful response.
export default function useApiData(path) {
  const { api, toast } = useApp();
  const [data, setData] = useState(null);

  const reload = useCallback(async () => {
    try {
      setData(await api(path));
    } catch (error) {
      toast("Could not load this page", error.message, true);
    }
  }, [api, toast, path]);

  useEffect(() => { reload(); }, [reload]);
  return { data, reload, setData };
}
