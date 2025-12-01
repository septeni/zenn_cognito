import { useState } from "react";
import { client } from "../../api.ts";
import { isAxiosError } from "axios";
import { SetUpMfa } from "./SetUpMfa.tsx";
import { VerifyMfa } from "./VerifyMfa.tsx";

type SignInResponse = {
  session: string;
  challenge: string;
  qrcode?: string;
};

export const SignIn = () => {
  const [error, setError] = useState<string | null>(null);
  const [challenge, setChallenge] = useState<
    "MFA_SETUP" | "SOFTWARE_TOKEN_MFA" | null
  >(null);
  const [qrCode, setQrCode] = useState<string>("");
  const [session, setSession] = useState<string>("");
  const [email, setEmail] = useState<string>("");

  const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();

    const formData = new FormData(e.currentTarget);
    const email = formData.get("email");
    const password = formData.get("password");
    setEmail(email as string);

    try {
      const res = await client.post<SignInResponse>("auth/sign-in", {
        email,
        password,
      });

      setSession(res.data.session);
      if (
        res.data.challenge !== "MFA_SETUP" &&
        res.data.challenge !== "SOFTWARE_TOKEN_MFA"
      )
        throw "予期しないエラー";
      setChallenge(res.data.challenge);

      if (res.data.challenge === "MFA_SETUP") {
        if (!res.data.qrcode) throw "予期しないエラー";
        setQrCode(res.data.qrcode);
      }
    } catch (e) {
      if (isAxiosError(e)) {
        setError(e.response?.data.message);
      }
      setError("予期しないエラー");
    }
  };

  if (challenge === "MFA_SETUP")
    return <SetUpMfa qrcode={qrCode} session={session} email={email} />;

  if (challenge === "SOFTWARE_TOKEN_MFA")
    return <VerifyMfa session={session} email={email} />;

  return (
    <form onSubmit={handleSubmit}>
      <h2>ログインフォーム</h2>
      <div>
        <label htmlFor="email">メールアドレス</label>
        <input type="text" id="email" name="email" required />
      </div>
      <div>
        <label htmlFor="password">パスワード</label>
        <input type="password" id="password" name="password" required />
      </div>
      {error && <p style={{ color: "red" }}>{error}</p>}
      <button type="submit">ログイン</button>
    </form>
  );
};
