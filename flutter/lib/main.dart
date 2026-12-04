import 'package:material_ui/material_ui.dart';

import 'api.dart';
import 'menu_screen.dart';

void main() {
  runApp(MinaCoffeeApp(api: MinaApi()));
}

class MinaCoffeeApp extends StatelessWidget {
  const MinaCoffeeApp({super.key, required this.api});

  final MinaApi api;

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Mina Coffee',
      theme: ThemeData(colorSchemeSeed: const Color(0xFF6B3E26)),
      home: MenuScreen(api: api),
    );
  }
}
