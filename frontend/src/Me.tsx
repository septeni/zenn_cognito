import { clientWithToken } from "./api.ts";
import { useEffect, useState } from "react";
import { isAxiosError } from "axios";

export const Me = () => {
  const [message, setMessage] = useState("");

  useEffect(() => {
    clientWithToken
      .get("/users/me")
      .then((res) => {
        setMessage(`ログインに成功しました！\n こんにちは${res.data} さん`);
      })
      .catch((e) => {
        if (isAxiosError(e) && e.response?.status === 401) {
          setMessage("ログインに失敗しました");
          return;
        }
        setMessage("不明なエラー");
      });
  }, []);

  return <p>{message}</p>;
};
