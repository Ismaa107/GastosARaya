import {createContext} from "react";

// createContext: crea un "tablón" compartido. Un componente Provider publica en él un valor
// y cualquier componente de dentro lo lee con useContext, sin pasarlo por props de padre a hijo.
const AuthContext = createContext (null);

export default AuthContext;
