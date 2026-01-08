import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

class Test3DPage extends StatefulWidget {
  final String filePath;

  Test3DPage(this.filePath);

  @override
  State<StatefulWidget> createState() => _Test3DState();
}

class _Test3DState extends State<Test3DPage> with AutomaticKeepAliveClientMixin {
  @override
  bool get wantKeepAlive => true;

  @override
  Widget build(BuildContext context) {
    return Center(
      child: AndroidView(
        viewType: "android/Image3DView",
        creationParams: {'filePath': widget.filePath},
        creationParamsCodec: StandardMessageCodec(),
      ),
    );
  }
}
