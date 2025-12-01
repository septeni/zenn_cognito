import { client } from "../../api.ts";
import * as React from "react";
import { isAxiosError } from "axios";
import { useState } from "react";
import { ConfirmSignUp } from "./ConfirmSignUp";

export const SignUp = () => {
  const [error, setError] = useState<string | null>(null);
  const [step, setStep] = useState<"signup" | "confirm">("signup");
  const [email, setEmail] = useState<string>("");

  const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();

    const formData = new FormData(e.currentTarget);
    const emailValue = formData.get("email") as string;
    const name = formData.get("name");
    const password = formData.get("password");
    try {
      await client.post("auth/sign-up", { email: emailValue, password, name });
      setEmail(emailValue);
      setStep("confirm");
    } catch (e) {
      if (isAxiosError(e)) {
        setError(e.response?.data.message);
        return;
      }
      setError("予期しないエラー");
    }
  };

  if (step === "confirm") {
    return <ConfirmSignUp email={email} />;
  }

  return (
    <form onSubmit={handleSubmit}>
      <h2>サインアップフォーム</h2>
      <div>
        <label htmlFor="name">名前</label>
        <input type="name" id="name" name="name" required />
      </div>
      <div>
        <label htmlFor="email">メールアドレス</label>
        <input type="email" id="email" name="email" required />
      </div>
      <div>
        <label htmlFor="password">パスワード</label>
        <input type="password" id="password" name="password" required />
      </div>
      {error && <p style={{ color: "red" }}>{error}</p>}
      <button type="submit">サインアップ</button>
    </form>
  );
};
