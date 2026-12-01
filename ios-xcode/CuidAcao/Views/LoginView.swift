import SwiftUI

struct LoginView: View {
    @EnvironmentObject var store: CuidAcaoStore
    @State private var isRegister = false
    @State private var identifier = ""
    @State private var password = ""
    @State private var regName = ""
    @State private var regDoc = ""
    @State private var regBairro = ""
    @State private var regPass = ""

    var body: some View {
        ScrollView {
            VStack(spacing: 16) {
                HStack {
                    Spacer()
                    Button { store.toggleQuickTheme() } label: {
                        Image(systemName: "circle.lefthalf.filled")
                            .padding(8)
                            .background(Color(.secondarySystemBackground))
                            .clipShape(Circle())
                    }
                    Button { store.stepFontSize() } label: {
                        Text("A+")
                            .font(.caption.weight(.heavy))
                            .padding(.horizontal, 10)
                            .padding(.vertical, 6)
                            .background(Color.brandLight)
                            .foregroundColor(Color.brandDark)
                            .clipShape(Capsule())
                    }
                }

                CuidAcaoLogoBadge(size: 68)
                Text("cuidAÇÃO")
                    .font(.title.weight(.heavy))
                Text("Saúde, Meio Ambiente e Proteção Animal")
                    .font(.subheadline)
                    .foregroundColor(.secondary)
                    .multilineTextAlignment(.center)

                Picker("Modo", selection: $isRegister) {
                    Text("Entrar").tag(false)
                    Text("Criar Conta").tag(true)
                }
                .pickerStyle(.segmented)

                CuidAcaoCard {
                    if !isRegister {
                        TextField("E-mail ou CPF", text: $identifier)
                            .textFieldStyle(.roundedBorder)
                            .autocapitalization(.none)
                        SecureField("Senha", text: $password)
                            .textFieldStyle(.roundedBorder)

                        Button {
                            _ = store.login(identifier: identifier, password: password)
                        } label: {
                            Text("Entrar no aplicativo")
                                .font(.headline)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 10)
                        }
                        .buttonStyle(.borderedProminent)
                        .tint(Color.brandPrimary)

                        Button {
                            identifier = "morador@cuidacao.org.br"
                            password = "cuidacao2026"
                            store.showToast("Credenciais de demonstração preenchidas.")
                        } label: {
                            Text("Preencher acesso demonstração")
                                .frame(maxWidth: .infinity)
                        }
                        .buttonStyle(.bordered)
                    } else {
                        TextField("Nome completo", text: $regName).textFieldStyle(.roundedBorder)
                        TextField("E-mail ou CPF", text: $regDoc)
                            .textFieldStyle(.roundedBorder)
                            .autocapitalization(.none)
                        TextField("Bairro (ex: Pitangueiras, Guarujá)", text: $regBairro).textFieldStyle(.roundedBorder)
                        SecureField("Criar senha", text: $regPass).textFieldStyle(.roundedBorder)

                        Button {
                            _ = store.register(name: regName, doc: regDoc, bairro: regBairro, password: regPass)
                        } label: {
                            Text("Cadastrar e acessar")
                                .font(.headline)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 10)
                        }
                        .buttonStyle(.borderedProminent)
                        .tint(Color.brandPrimary)
                    }
                }
            }
            .padding(20)
        }
        .background(Color(.systemGroupedBackground))
    }
}
