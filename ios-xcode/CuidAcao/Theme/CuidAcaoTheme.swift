import SwiftUI

extension Color {
    static let brandPrimary = Color(red: 0.082, green: 0.600, blue: 0.278) // #159947
    static let brandDark = Color(red: 0.059, green: 0.439, blue: 0.200)    // #0F7033
    static let brandLight = Color(red: 0.863, green: 0.949, blue: 0.894)   // #DCF2E4

    init(hex: String) {
        let clean = hex.trimmingCharacters(in: CharacterSet.alphanumerics.inverted)
        var int: UInt64 = 0
        Scanner(string: clean).scanHexInt64(&int)
        let r = Double((int >> 16) & 0xFF) / 255.0
        let g = Double((int >> 8) & 0xFF) / 255.0
        let b = Double(int & 0xFF) / 255.0
        self.init(red: r, green: g, blue: b)
    }
}

struct CuidAcaoLogoBadge: View {
    var size: CGFloat = 44
    var body: some View {
        ZStack {
            RoundedRectangle(cornerRadius: size * 0.28, style: .continuous)
                .fill(Color.brandPrimary)
                .frame(width: size, height: size)
            Image(systemName: "leaf.fill")
                .font(.system(size: size * 0.48, weight: .bold))
                .foregroundColor(.white)
        }
    }
}

struct PillTag: View {
    let text: String
    var bg: Color = Color.brandPrimary.opacity(0.14)
    var fg: Color = Color.brandPrimary

    var body: some View {
        Text(text)
            .font(.caption.weight(.bold))
            .padding(.horizontal, 10)
            .padding(.vertical, 4)
            .background(bg)
            .foregroundColor(fg)
            .clipShape(Capsule())
    }
}

struct CuidAcaoCard<Content: View>: View {
    let content: Content
    init(@ViewBuilder content: () -> Content) {
        self.content = content()
    }
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            content
        }
        .padding(14)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color(.secondarySystemGroupedBackground))
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .stroke(Color.brandPrimary.opacity(0.16), lineWidth: 1)
        )
    }
}
