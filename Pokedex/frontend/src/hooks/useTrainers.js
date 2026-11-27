import { useEffect, useState } from "react";
import { trainerApi } from "../services/api";

// Carrega os treinadores da API (desafio opcional).
export default function useTrainers() {
  const [trainers, setTrainers] = useState([]);
  const [status, setStatus] = useState("loading"); // loading | ok | error

  useEffect(() => {
    let active = true;
    trainerApi
      .list()
      .then((data) => {
        if (active) {
          setTrainers(data);
          setStatus("ok");
        }
      })
      .catch(() => {
        if (active) setStatus("error");
      });
    return () => {
      active = false;
    };
  }, []);

  return { trainers, status };
}
