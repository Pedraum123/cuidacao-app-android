import SwiftUI

struct SaudeView: View {
    @EnvironmentObject var store: CuidAcaoStore
    @State private var medSearch = ""
    @State private var medCat = "todos"

    let categories = [
        ("todos", "Todos"),
        ("favoritos", "Favoritos"),
        ("pressao", "Pressão"),
        ("diabetes", "Diabetes"),
        ("asma", "Asma"),
        ("dor", "Dor/Febre"),
        ("saude_mental", "Saúde Mental")
    ]

    var filteredMeds: [Medicamento] {
        CuidAcaoData.medicamentos.filter { m in
            let matchCat: Bool
            if medCat == "todos" { matchCat = true }
            else if medCat == "favoritos" { matchCat = store.favoriteMedIds.contains(m.id) }
            else { matchCat = m.categoria == medCat }

            let q = medSearch.trimmingCharacters(in: .whitespaces)
            let matchQ = q.isEmpty ||
                m.nome.localizedCaseInsensitiveContains(q) ||
                m.dosagem.localizedCaseInsensitiveContains(q) ||
                m.locais.localizedCaseInsensitiveContains(q)
            return matchCat && matchQ
        }
    }

    var filteredFarmacias: [FarmaciaPopular] {
        let q = store.fpQuery.trimmingCharacters(in: .whitespaces)
        let digitsOnly = q.allSatisfy { $0.isNumber || $0 == "-" }
        if q.isEmpty || digitsOnly { return CuidAcaoData.farmaciasPopulares }
        return CuidAcaoData.farmaciasPopulares.filter {
            $0.nome.localizedCaseInsensitiveContains(q) ||
            $0.bairro.localizedCaseInsensitiveContains(q) ||
            $0.endereco.localizedCaseInsensitiveContains(q)
        }
    }

    var body: some View {
        VStack(spacing: 0) {
            Picker("Seção", selection: $store.saudeSubTab) {
                Text("Guia SUS / RENAME").tag(0)
                Text("Farmácia Popular").tag(1)
            }
            .pickerStyle(.segmented)
            .padding()

            ScrollView {
                VStack(spacing: 12) {
                    if store.saudeSubTab == 0 {
                        TextField("Buscar medicamento (ex: Losartana)...", text: $medSearch)
                            .textFieldStyle(.roundedBorder)

                        ScrollView(.horizontal, showsIndicators: false) {
                            HStack(spacing: 8) {
                                ForEach(categories, id: \.0) { key, label in
                                    Button { medCat = key } label: {
                                        Text(label)
                                            .font(.caption.weight(.semibold))
                                            .padding(.horizontal, 12)
                                            .padding(.vertical, 6)
                                            .background(medCat == key ? Color.brandPrimary : Color(.secondarySystemGroupedBackground))
                                            .foregroundColor(medCat == key ? .white : .primary)
                                            .clipShape(Capsule())
                                    }
                                }
                            }
                        }

                        ForEach(filteredMeds) { med in
                            let isFav = store.favoriteMedIds.contains(med.id)
                            let isAlert = store.subscribedMedAlerts.contains(med.id)
                            CuidAcaoCard {
                                HStack {
                                    VStack(alignment: .leading) {
                                        Text(med.nome).font(.headline)
                                        Text(med.dosagem).font(.subheadline).foregroundColor(Color.brandPrimary)
                                    }
                                    Spacer()
                                    Button { store.toggleFavoriteMed(med.id) } label: {
                                        Image(systemName: isFav ? "star.fill" : "star")
                                            .foregroundColor(Color.brandPrimary)
                                    }
                                }
                                Text("Receita: \(med.receita)").font(.footnote)
                                Text("Documentos: \(med.docs)").font(.footnote)
                                Text("Locais: \(med.locais)").font(.footnote).foregroundColor(.secondary)

                                HStack {
                                    Button { store.toggleMedAlert(med) } label: {
                                        Label(isAlert ? "Alerta ativo" : "Avisar chegada", systemImage: isAlert ? "bell.badge.fill" : "bell")
                                            .font(.caption.weight(.semibold))
                                    }
                                    .buttonStyle(.borderedProminent)
                                    .tint(Color.brandPrimary)

                                    Button {
                                        store.speak("\(med.nome), \(med.dosagem). \(med.receita). Disponível em \(med.locais).")
                                    } label: {
                                        Label("Ouvir", systemImage: "speaker.wave.2.fill")
                                            .font(.caption.weight(.semibold))
                                    }
                                    .buttonStyle(.bordered)
                                }
                            }
                        }
                    } else {
                        TextField("CEP (8 dígitos) ou bairro (ex: Pitangueiras)...", text: Binding(
                            get: { store.fpQuery },
                            set: { store.searchCep($0) }
                        ))
                        .textFieldStyle(.roundedBorder)

                        if store.isLoadingCep { ProgressView() }
                        if let status = store.cepStatus {
                            PillTag(text: status)
                        }

                        ForEach(filteredFarmacias) { fp in
                            CuidAcaoCard {
                                Text(fp.nome).font(.headline)
                                Text("\(fp.endereco) — \(fp.cidade)/\(fp.uf)").font(.footnote)
                                Text("CEP: \(fp.cep) • Tel: \(fp.telefone)").font(.footnote)
                                Text("Horário: \(fp.horario)").font(.footnote).foregroundColor(.secondary)
                                Text(fp.beneficios).font(.caption.weight(.semibold)).foregroundColor(Color.brandPrimary)
                                Button {
                                    store.focusOnMap(lat: fp.lat, lng: fp.lng)
                                } label: {
                                    Label("Ver no mapa", systemImage: "mappin.and.ellipse")
                                        .font(.caption.weight(.semibold))
                                }
                                .buttonStyle(.bordered)
                            }
                        }
                    }
                }
                .padding(.horizontal, 16)
                .padding(.bottom, 20)
            }
        }
        .background(Color(.systemGroupedBackground))
        .navigationTitle("Saúde & Farmácia")
        .navigationBarTitleDisplayMode(.inline)
    }
}
