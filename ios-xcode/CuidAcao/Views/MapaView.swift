import SwiftUI
import MapKit

struct MapaView: View {
    @EnvironmentObject var store: CuidAcaoStore
    @State private var position: MapCameraPosition = .region(
        MKCoordinateRegion(
            center: CLLocationCoordinate2D(latitude: -23.9932, longitude: -46.2568),
            span: MKCoordinateSpan(latitudeDelta: 0.08, longitudeDelta: 0.08)
        )
    )

    let filters = [
        ("todos", "Todas"),
        ("saude", "Saúde Pública"),
        ("ambiental", "Meio Ambiente"),
        ("animal", "Proteção Animal")
    ]

    var filtered: [OngLocation] {
        if store.mapCategoryFilter == "todos" { return CuidAcaoData.ongsLocations }
        return CuidAcaoData.ongsLocations.filter { $0.type == store.mapCategoryFilter }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 8) {
                        ForEach(filters, id: \.0) { key, label in
                            Button { store.mapCategoryFilter = key } label: {
                                Text(label)
                                    .font(.caption.weight(.semibold))
                                    .padding(.horizontal, 12)
                                    .padding(.vertical, 6)
                                    .background(store.mapCategoryFilter == key ? Color.brandPrimary : Color(.secondarySystemGroupedBackground))
                                    .foregroundColor(store.mapCategoryFilter == key ? .white : .primary)
                                    .clipShape(Capsule())
                            }
                        }
                    }
                }

                Map(position: $position) {
                    ForEach(filtered) { ong in
                        Marker(ong.name, coordinate: CLLocationCoordinate2D(latitude: ong.lat, longitude: ong.lng))
                            .tint(Color(hex: ong.colorHex))
                    }
                }
                .frame(height: 250)
                .clipShape(RoundedRectangle(cornerRadius: 16))

                ForEach(filtered) { ong in
                    CuidAcaoCard {
                        PillTag(
                            text: ong.badge,
                            bg: Color(hex: ong.colorHex).opacity(0.16),
                            fg: Color(hex: ong.colorHex)
                        )
                        Text(ong.name).font(.headline)
                        Text(ong.atuacao).font(.footnote)
                        Text("Endereço: \(ong.address)").font(.caption).foregroundColor(.secondary)
                        Text("Contato: \(ong.contact)").font(.caption.weight(.semibold))
                        Text("Horário: \(ong.hours)").font(.caption).foregroundColor(.secondary)
                    }
                }
            }
            .padding(16)
        }
        .background(Color(.systemGroupedBackground))
        .navigationTitle("Mapa de ONGs")
        .navigationBarTitleDisplayMode(.inline)
        .onAppear {
            if let focus = store.mapFocusCoord {
                position = .region(
                    MKCoordinateRegion(
                        center: CLLocationCoordinate2D(latitude: focus.0, longitude: focus.1),
                        span: MKCoordinateSpan(latitudeDelta: 0.025, longitudeDelta: 0.025)
                    )
                )
            }
        }
    }
}
