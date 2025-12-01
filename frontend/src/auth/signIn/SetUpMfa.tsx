import { useState } from "react";
import { client } from "../../api.ts";
import { isAxiosError } from "axios";
import { QRCodeSVG } from "qrcode.react";
import * as React from "react";
import { useLocation } from "wouter";

type SetUpMfaProps = {
  qrcode: string;
  session: string;
  email: string;
};

type SetUpMfaResponse = {
  token: string;
  refreshToken: string;
};

export const SetUpMfa = ({ qrcode, session, email }: SetUpMfaProps) => {
  const [error, setError] = useState<string | null>(null);
  const [_, navigate] = useLocation();

  const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();

    const formData = new FormData(e.currentTarget);
    const confirmationCode = formData.get("confirmationCode");

    try {
      // TODO: 修正する
      const res = await client.post<SetUpMfaResponse>("auth/setup-mfa", {
        code: confirmationCode,
        session,
        email,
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
      <h2>MFAのセットアップ</h2>
      <p>QRコードを読み取ってMFAを設定してください</p>
      <QRCodeSVG value={qrcode} />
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
