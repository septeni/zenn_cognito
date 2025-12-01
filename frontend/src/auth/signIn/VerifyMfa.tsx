import { useState } from "react";
import { client } from "../../api.ts";
import { isAxiosError } from "axios";
import * as React from "react";
import { useLocation } from "wouter";

type VerifyMfaProps = {
  session: string;
  email: string;
};

type VerifyMfaResponse = {
  token: string;
  refreshToken: string;
};

export const VerifyMfa = ({ session, email }: VerifyMfaProps) => {
  const [error, setError] = useState<string | null>(null);
  const [, navigate] = useLocation();

  const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();

    const formData = new FormData(e.currentTarget);
    const code = formData.get("confirmationCode");

    try {
      const res = await client.post<VerifyMfaResponse>("auth/verify-mfa", {
        session,
        email,
        code,
      });

      localStorage.setItem("token", res.data.token);
      localStorage.setItem("refreshToken", res.data.refreshToken);
      navigate("/me");
    } catch (e) {
      if (isAxiosError(e)) {
        setError(e.response?.data.message);
      }
      setError("予期しないエラー");
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      <h2>ログインフォーム</h2>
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
      <button type="submit">ログイン</button>
    </form>
  );
};
