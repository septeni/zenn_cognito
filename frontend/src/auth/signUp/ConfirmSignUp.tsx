import { client } from "../../api.ts";
import * as React from "react";
import { isAxiosError } from "axios";
import { useLocation } from "wouter";

type ConfirmSignUpProps = {
  email: string;
};

export const ConfirmSignUp = ({ email }: ConfirmSignUpProps) => {
  const [error, setError] = React.useState<string | null>(null);
  const [_, navigate] = useLocation();

  const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();

    const formData = new FormData(e.currentTarget);
    const confirmationCode = formData.get("confirmationCode");

    try {
      await client.post("auth/confirm-sign-up", {
        email,
        code: confirmationCode,
      });
      navigate("/auth/sign-in");
    } catch (e) {
      if (isAxiosError(e)) {
        setError(e.response?.data.message);
        return;
      }
      setError("予期しないエラー");
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      <h2>アカウント確認</h2>
      <p>メールに送信された確認コードを入力してください。</p>
      <div>
        <label htmlFor="confirmationCode">確認コード</label>
        <input
          type="text"
          id="confirmationCode"
          name="confirmationCode"
          required
          placeholder="6桁の確認コードを入力"
          maxLength={6}
          pattern="[0-9]{6}"
        />
      </div>
      {error && <p style={{ color: "red" }}>{error}</p>}
      <button type="submit">アカウントを確認</button>
    </form>
  );
};
