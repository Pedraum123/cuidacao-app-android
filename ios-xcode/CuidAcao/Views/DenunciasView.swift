import SwiftUI
import PhotosUI

struct DenunciasView: View {
    @EnvironmentObject var store: CuidAcaoStore
    @State private var showForm = false
    @State private var filterCat = "Todos"

    @State private var categoria = "Ambiental"
    @State private var tipoSelecionado = CuidAcaoData.denunciaTypes["Ambiental"]?.first ?? "Outro"
    @State private var outroTipo = ""
    @State private var local = ""
    @State private var descricao = ""
    @State private var coords: (Double, Double)? = nil
    @State private var selectedPhoto: PhotosPickerItem? = nil
    @State private var hasPhoto = false

    var filtered: [DenunciaItem] {
        if filterCat == "Todos" { return store.denuncias }
        return store.denuncias.filter { $0.categoria == filterCat }
    }

    var body: some View {
        ScrollView {
            VStack(spacing: 12) {
                if showForm {
                    CuidAcaoCard {
                        Text("Nova Denúncia").font(.headline)
                        Picker("Categoria", selection: $categoria) {
                            Text("Ambiental").tag("Ambiental")
                            Text("Proteção Animal").tag("Proteção Animal")
                        }
                        .pickerStyle(.segmented)
                        .onChange(of: categoria) { _, newVal in
                            tipoSelecionado = CuidAcaoData.denunciaTypes[newVal]?.first ?? "Outro"
                        }

                        Picker("Tipo", selection: $tipoSelecionado) {
                            ForEach((CuidAcaoData.denunciaTypes[categoria] ?? []) + ["Outro"], id: \.self) { t in
                                Text(t).tag(t)
                            }
                        }
                        .pickerStyle(.menu)

                        if tipoSelecionado == "Outro" {
                            TextField("Descreva o tipo", text: $outroTipo).textFieldStyle(.roundedBorder)
                        }

                        TextField("Endereço ou ponto de referência", text: $local).textFieldStyle(.roundedBorder)

                        Button {
                            coords = (-23.9932, -46.2568)
                            if local.isEmpty { local = "Guarujá - SP (GPS: -23.9932, -46.2568)" }
                            store.showToast("Coordenadas GPS vinculadas.")
                        } label: {
                            Label("Usar localização GPS", systemImage: "location.fill").font(.caption.weight(.semibold))
                        }
                        .buttonStyle(.bordered)

                        TextEditor(text: $descricao)
                            .frame(minHeight: 90)
                            .overlay(RoundedRectangle(cornerRadius: 8).stroke(Color.secondary.opacity(0.3)))

                        PhotosPicker(selection: $selectedPhoto, matching: .images) {
                            Label(hasPhoto ? "Foto anexada ✓" : "Anexar foto da galeria", systemImage: "photo")
                                .font(.caption.weight(.semibold))
                        }
                        .onChange(of: selectedPhoto) { _, item in
                            hasPhoto = (item != nil)
                            if hasPhoto { store.showToast("Foto anexada à denúncia.") }
                        }

                        HStack {
                            Button("Cancelar") { showForm = false }.buttonStyle(.bordered)
                            Spacer()
                            Button("Enviar Denúncia") {
                                let finalTipo = tipoSelecionado == "Outro" ? (outroTipo.isEmpty ? "Outro" : outroTipo) : tipoSelecionado
                                if store.submitDenuncia(categoria: categoria, tipo: finalTipo, local: local, descricao: descricao, lat: coords?.0, lng: coords?.1) {
                                    local = ""; descricao = ""; outroTipo = ""; hasPhoto = false
                                    showForm = false
                                }
                            }
                            .buttonStyle(.borderedProminent)
                            .tint(Color.brandPrimary)
                        }
                    }
                } else {
                    HStack {
                        ForEach(["Todos", "Ambiental", "Proteção Animal"], id: \.self) { cat in
                            Button { filterCat = cat } label: {
                                Text(cat)
                                    .font(.caption.weight(.semibold))
                                    .padding(.horizontal, 12)
                                    .padding(.vertical, 6)
                                    .background(filterCat == cat ? Color.brandPrimary : Color(.secondarySystemGroupedBackground))
                                    .foregroundColor(filterCat == cat ? .white : .primary)
                                    .clipShape(Capsule())
                            }
                        }
                        Spacer()
                    }

                    ForEach(filtered) { item in
                        CuidAcaoCard {
                            HStack {
                                PillTag(text: item.categoria)
                                Spacer()
                                Text(item.protocolo)
                                    .font(.caption.weight(.heavy))
                                    .foregroundColor(Color.brandPrimary)
                            }
                            Text(item.tipo).font(.headline)
                            Text("Local: \(item.local)").font(.footnote)
                            Text(item.descricao).font(.footnote).foregroundColor(.secondary)
                            HStack {
                                Text("Status: \(item.status)").font(.caption.weight(.semibold)).foregroundColor(Color.brandPrimary)
                                Spacer()
                                Button {
                                    UIPasteboard.general.string = item.protocolo
                                    store.showToast("Protocolo \(item.protocolo) copiado!")
                                } label: {
                                    Image(systemName: "doc.on.doc")
                                }
                                if item.autorEmail != "sistema" {
                                    Button(role: .destructive) { store.deleteDenuncia(item.id) } label: {
                                        Image(systemName: "trash")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            .padding(16)
        }
        .background(Color(.systemGroupedBackground))
        .navigationTitle("Denúncias")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                Button { showForm.toggle() } label: {
                    Label(showForm ? "Lista" : "Nova", systemImage: showForm ? "list.bullet" : "plus.circle.fill")
                }
            }
        }
    }
}
