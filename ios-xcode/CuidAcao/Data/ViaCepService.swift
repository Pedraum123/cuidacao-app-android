import Foundation

struct ViaCepResult: Decodable, Equatable {
    let cep: String?
    let logradouro: String?
    let bairro: String?
    let localidade: String?
    let uf: String?
    let erro: Bool?
}

enum ViaCepService {
    static func lookup(rawCep: String) async -> ViaCepResult? {
        let digits = rawCep.filter { $0.isNumber }
        guard digits.count == 8, let url = URL(string: "https://viacep.com.br/ws/\(digits)/json/") else {
            return nil
        }
        do {
            let (data, response) = try await URLSession.shared.data(from: url)
            guard let http = response as? HTTPURLResponse, http.statusCode == 200 else { return nil }
            let decoded = try JSONDecoder().decode(ViaCepResult.self, from: data)
            if decoded.erro == true { return nil }
            return decoded
        } catch {
            return nil
        }
    }
}
