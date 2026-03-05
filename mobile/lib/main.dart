import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:http/http.dart' as http;

void main() {
  runApp(const CashaGachaApp());
}

class CashaGachaApp extends StatelessWidget {
  const CashaGachaApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      title: 'CashaGacha',
      theme: ThemeData(
        colorSchemeSeed: Colors.indigo,
        useMaterial3: true,
      ),
      home: const HomePage(),
    );
  }
}

class HomePage extends StatefulWidget {
  const HomePage({super.key});

  @override
  State<HomePage> createState() => _HomePageState();
}

class _HomePageState extends State<HomePage> {
  final TextEditingController _username = TextEditingController(text: 'iago');
  final String baseUrl = 'http://10.0.2.2:8080/api'; // Cambiar según dispositivo

  String? userId;
  String output = 'Registra usuario y empieza a tirar.';

  Future<void> register() async {
    final res = await http.post(Uri.parse('$baseUrl/users/register?username=${_username.text}'));
    final data = jsonDecode(res.body);
    setState(() {
      userId = data['userId'];
      output = 'Usuario: ${data['username']}
ID: $userId';
    });
  }

  Future<void> dailyPull() async {
    if (userId == null) return;
    final res = await http.post(Uri.parse('$baseUrl/pulls/daily/$userId'));
    setState(() => output = const JsonEncoder.withIndent('  ').convert(jsonDecode(res.body)));
  }

  Future<void> adPull() async {
    if (userId == null) return;
    final res = await http.post(Uri.parse('$baseUrl/pulls/ad/$userId'));
    setState(() => output = const JsonEncoder.withIndent('  ').convert(jsonDecode(res.body)));
  }

  Future<void> collection() async {
    if (userId == null) return;
    final res = await http.get(Uri.parse('$baseUrl/users/$userId/collection'));
    setState(() => output = const JsonEncoder.withIndent('  ').convert(jsonDecode(res.body)));
  }

  Future<void> leaderboard() async {
    final res = await http.get(Uri.parse('$baseUrl/leaderboard'));
    setState(() => output = const JsonEncoder.withIndent('  ').convert(jsonDecode(res.body)));
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('CashaGacha MVP')),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            TextField(
              controller: _username,
              decoration: const InputDecoration(
                labelText: 'Username',
                border: OutlineInputBorder(),
              ),
            ),
            const SizedBox(height: 12),
            Wrap(
              spacing: 8,
              runSpacing: 8,
              children: [
                FilledButton(onPressed: register, child: const Text('Registrar')),
                FilledButton(onPressed: dailyPull, child: const Text('Tirada diaria')),
                OutlinedButton(onPressed: adPull, child: const Text('Tirada anuncio')),
                OutlinedButton(onPressed: collection, child: const Text('Colección')),
                OutlinedButton(onPressed: leaderboard, child: const Text('Leaderboard')),
              ],
            ),
            const SizedBox(height: 16),
            const Text('Respuesta API:', style: TextStyle(fontWeight: FontWeight.bold)),
            const SizedBox(height: 8),
            Expanded(
              child: Container(
                width: double.infinity,
                padding: const EdgeInsets.all(12),
                decoration: BoxDecoration(
                  color: Colors.black87,
                  borderRadius: BorderRadius.circular(12),
                ),
                child: SingleChildScrollView(
                  child: Text(output, style: const TextStyle(color: Colors.greenAccent, fontFamily: 'monospace')),
                ),
              ),
            )
          ],
        ),
      ),
    );
  }
}
