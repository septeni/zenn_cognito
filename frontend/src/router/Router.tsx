import { Route, Switch } from "wouter";
import { SignIn } from "../auth/signIn/SignIn.tsx";
import { SignUp } from "../auth/signUp/SignUp.tsx";
import { Index } from "../index.tsx";
import { Me } from "../Me.tsx";

export const Router = () => (
  <>
    <Switch>
      <Route path="/" component={Index}></Route>
      <Route path="/auth/sign-in" component={SignIn} />
      <Route path="/auth/sign-up" component={SignUp}></Route>
      <Route path="/me" component={Me} />
      <Route>404: No such page!</Route>
    </Switch>
  </>
);
