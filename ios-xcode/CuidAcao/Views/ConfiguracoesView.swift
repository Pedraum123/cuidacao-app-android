import SwiftUI

struct ConfiguracoesView: View {
    @EnvironmentObject var store: CuidAcaoStore
    @State private var editing = false
    @State private var editName = ""
    @State private var editBairro = ""

    var body: some View {
        ScrollView {
            VStack(spacing: 14) {
                CuidAcaoCard {
                    Text(store.currentUser?.name ?? "Morador").font(.headline)
                    Text("\(store.currentUser?.identifier ?? "") • \(store.currentUser?.bairro ?? "")")
                        .font(.footnote)
                        .foregroundColor(.secondary)

                    if editing {
                        TextField("Nome", text: $editName).textFieldStyle(.roundedBorder)
                        TextField("Bairro", text: $editBairro).textFieldStyle(.roundedBorder)
                        HStack {
                            Button("Salvar") {
                                store.updateProfile(name: editName, bairro: editBairro)
                                editing = false
                            }
                            .buttonStyle(.borderedProminent)
                            .tint(Color.brandPrimary)
                            Button("Cancelar") { editing = false }.buttonStyle(.bordered)
                        }
                    } else {
                        Button("Editar perfil") {
                            editName = store.currentUser?.name ?? ""
                            editBairro = store.currentUser?.bairro ?? ""
                            editing = true
                        }
                        .buttonStyle(.bordered)
                    }
                }

                CuidAcaoCard {
                    Text("Aparência").font(.headline)
                    Picker("Tema", selection: Binding(
                        get: { store.prefs.themeMode },
                        set: { store.prefs.themeMode = $0; store.savePrefs() }
                    )) {
                        ForEach(ThemeOption.allCases, id: \.self) { opt in
                            Text(opt.rawValue).tag(opt)
                        }
                    }
                    .pickerStyle(.segmented)

                    Text("Tamanho da Fonte: \(CuidAcaoData.fontNames[min(store.prefs.fontIndex, 4)])")
                        .font(.footnote.weight(.semibold))
                    Slider(
                        value: Binding(
                            get: { Double(store.prefs.fontIndex) },
                            set: { store.prefs.fontIndex = Int($0.rounded()); store.savePrefs() }
                        ),
                        in: 0...4,
                        step: 1
                    )
                }

                CuidAcaoCard {
                    Text("Acessibilidade").font(.headline)
                    Toggle("Alto Contraste", isOn: Binding(get: { store.prefs.highContrast }, set: { store.prefs.highContrast = $0; store.savePrefs() }))
                    Toggle("Texto em Negrito", isOn: Binding(get: { store.prefs.boldText }, set: { store.prefs.boldText = $0; store.savePrefs() }))
                    Toggle("Espaçamento de Leitura", isOn: Binding(get: { store.prefs.readingSpacing }, set: { store.prefs.readingSpacing = $0; store.savePrefs() }))
                    Toggle("Botões Ampliados", isOn: Binding(get: { store.prefs.largeTargets }, set: { store.prefs.largeTargets = $0; store.savePrefs() }))
                    Toggle("Reduzir Animações", isOn: Binding(get: { store.prefs.reduceMotion }, set: { store.prefs.reduceMotion = $0; store.savePrefs() }))
                }

                CuidAcaoCard {
                    Text("Notificações").font(.headline)
                    Toggle("Alertas de Medicamentos", isOn: Binding(get: { store.prefs.medAlerts }, set: { store.prefs.medAlerts = $0; store.savePrefs() }))
                    Toggle("Alertas de Ações e ONGs", isOn: Binding(get: { store.prefs.ongAlerts }, set: { store.prefs.ongAlerts = $0; store.savePrefs() }))
                }

                Button(role: .destructive) {
                    store.logout()
                } label: {
                    Text("Sair da conta")
                        .font(.headline)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 10)
                }
                .buttonStyle(.borderedProminent)
            }
            .padding(16)
        }
        .background(Color(.systemGroupedBackground))
        .navigationTitle("Configurações")
        .navigationBarTitleDisplayMode(.inline)
    }
}
