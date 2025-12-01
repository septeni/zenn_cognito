import { Link } from "wouter";

export const Index = () => {
  return (
    <div>
      <Link to={"/auth/sign-up"}>SignUp</Link>
      <br />
      <Link to={"/auth/sign-in"}>SignIn</Link>
    </div>
  );
};
