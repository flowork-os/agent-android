use std::env;
use std::time::Duration;

#[tokio::main]
async fn main() {
    let args: Vec<String> = env::args().collect();
    if args.len() < 2 {
        eprintln!("curl: try 'curl --help' for more information");
        std::process::exit(2);
    }

    let mut url = String::new();
    let mut method = "GET".to_string();
    let mut data: Option<String> = None;
    let mut headers = Vec::new();
    let mut timeout_sec = 15;
    let mut silent = false;

    let mut i = 1;
    while i < args.len() {
        let arg = &args[i];
        if arg == "-s" || arg == "-sS" || arg == "--silent" {
            silent = true;
        } else if (arg == "-X" || arg == "--request") && i + 1 < args.len() {
            i += 1;
            method = args[i].to_uppercase();
        } else if (arg == "-d" || arg == "--data" || arg == "--data-raw") && i + 1 < args.len() {
            i += 1;
            data = Some(args[i].clone());
            if method == "GET" {
                method = "POST".to_string();
            }
        } else if (arg == "-H" || arg == "--header") && i + 1 < args.len() {
            i += 1;
            headers.push(args[i].clone());
        } else if (arg == "-m" || arg == "--max-time") && i + 1 < args.len() {
            i += 1;
            if let Ok(t) = args[i].parse::<u64>() {
                timeout_sec = t;
            }
        } else if !arg.starts_with('-') && url.is_empty() {
            url = arg.clone();
        }
        i += 1;
    }

    if url.is_empty() {
        if !silent {
            eprintln!("curl: no URL specified");
        }
        std::process::exit(2);
    }

    if !url.starts_with("http://") && !url.starts_with("https://") {
        url = format!("http://{}", url);
    }

    let client = match reqwest::Client::builder()
        .timeout(Duration::from_secs(timeout_sec))
        .danger_accept_invalid_certs(true)
        .build()
    {
        Ok(c) => c,
        Err(e) => {
            if !silent {
                eprintln!("curl: client build error: {}", e);
            }
            std::process::exit(1);
        }
    };

    let req_method = match method.as_str() {
        "POST" => reqwest::Method::POST,
        "PUT" => reqwest::Method::PUT,
        "DELETE" => reqwest::Method::DELETE,
        "PATCH" => reqwest::Method::PATCH,
        "HEAD" => reqwest::Method::HEAD,
        _ => reqwest::Method::GET,
    };

    let mut req = client.request(req_method, &url);

    for h in headers {
        if let Some((k, v)) = h.split_once(':') {
            req = req.header(k.trim(), v.trim());
        }
    }

    if let Some(body) = data {
        req = req.body(body);
    }

    match req.send().await {
        Ok(res) => {
            let status = res.status();
            match res.text().await {
                Ok(text) => {
                    print!("{}", text);
                    if status.is_success() {
                        std::process::exit(0);
                    } else {
                        std::process::exit(0);
                    }
                }
                Err(e) => {
                    if !silent {
                        eprintln!("curl: read error: {}", e);
                    }
                    std::process::exit(1);
                }
            }
        }
        Err(e) => {
            if !silent {
                eprintln!("curl: network error: {}", e);
            }
            std::process::exit(1);
        }
    }
}
