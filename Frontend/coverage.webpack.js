const path = require('path');
 
module.exports = {
  module: {
    rules: [
      {
        test: /\.[jt]s$/,
        include: path.join(__dirname, 'src'),
        exclude: [/\.spec\.ts$/],
        enforce: 'post',
        use: {
          loader: 'babel-loader',
          options: {
            plugins: ['istanbul'],
          },
        },
      },
    ],
  },
};